package com.upsjb.soporte.ej03_web.config;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Perfil {@code local}: inicia un motor PostgreSQL real embebido y persistente en disco
 * para ejecutar la aplicación localmente en equipos sin Docker ni servicio PostgreSQL externo.
 */
@Configuration
@Profile("local")
public class EmbeddedPostgresLocalConfig {

    private static final Logger log = LoggerFactory.getLogger(EmbeddedPostgresLocalConfig.class);

    private EmbeddedPostgres embeddedPostgres;

    @Bean
    public DataSource dataSource(
            @Value("${app.embedded-postgres.port:54339}") int port,
            @Value("${app.embedded-postgres.data-dir:.pgdata-local}") String dataDir
    ) throws IOException {
        Path directorio = Path.of(dataDir).toAbsolutePath();
        Files.createDirectories(directorio);
        log.info("Iniciando PostgreSQL real embebido (perfil local) en puerto {} y directorio {}", port, directorio);
        this.embeddedPostgres = EmbeddedPostgres.builder()
                .setPort(port)
                .setDataDirectory(directorio)
                .setCleanDataDirectory(false)
                .start();
        return embeddedPostgres.getPostgresDatabase();
    }

    @PreDestroy
    public void detener() {
        if (embeddedPostgres != null) {
            try {
                embeddedPostgres.close();
                log.info("PostgreSQL local embebido detenido correctamente.");
            } catch (IOException e) {
                log.warn("Error al cerrar PostgreSQL local embebido: {}", e.getMessage());
            }
        }
    }
}
