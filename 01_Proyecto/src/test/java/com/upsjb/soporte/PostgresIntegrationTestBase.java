package com.upsjb.soporte;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;

import java.io.IOException;

/**
 * Base para pruebas de integración contra un motor PostgreSQL real.
 * <ul>
 *   <li>Si Docker está disponible en el host, utiliza Testcontainers ({@code postgres:16-alpine}).</li>
 *   <li>Si Docker no está instalado, inicia automáticamente un servidor PostgreSQL real nativo
 *       vía Zonky Embedded PostgreSQL para ejecutar las mismas migraciones Flyway y SQL reales.</li>
 * </ul>
 */
public abstract class PostgresIntegrationTestBase {

    private static final Logger log = LoggerFactory.getLogger(PostgresIntegrationTestBase.class);

    private static final String JDBC_URL;
    private static final String USERNAME;
    private static final String PASSWORD;

    private static PostgreSQLContainer<?> testcontainerPostgres;
    private static EmbeddedPostgres embeddedPostgres;

    static {
        if (dockerDisponible()) {
            log.info("Docker detectado: iniciando Testcontainers PostgreSQL 16 para pruebas de integración.");
            testcontainerPostgres = new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("soporte_test")
                    .withUsername("postgres")
                    .withPassword("postgres");
            testcontainerPostgres.start();
            JDBC_URL = testcontainerPostgres.getJdbcUrl();
            USERNAME = testcontainerPostgres.getUsername();
            PASSWORD = testcontainerPostgres.getPassword();
        } else {
            log.info("Docker no disponible en el host: iniciando servidor PostgreSQL real vía Zonky Embedded Postgres.");
            try {
                embeddedPostgres = EmbeddedPostgres.builder().start();
                JDBC_URL = embeddedPostgres.getJdbcUrl("postgres", "postgres");
                USERNAME = "postgres";
                PASSWORD = "postgres";
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    try {
                        embeddedPostgres.close();
                    } catch (IOException ignored) {
                    }
                }));
            } catch (IOException e) {
                throw new IllegalStateException("No se pudo iniciar PostgreSQL embebido para pruebas", e);
            }
        }
    }

    private static boolean dockerDisponible() {
        try {
            return DockerClientFactory.instance().isDockerAvailable();
        } catch (Throwable ex) {
            return false;
        }
    }

    @DynamicPropertySource
    static void configurarDatasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> JDBC_URL);
        registry.add("spring.datasource.username", () -> USERNAME);
        registry.add("spring.datasource.password", () -> PASSWORD);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        registry.add("spring.flyway.enabled", () -> "true");
    }
}
