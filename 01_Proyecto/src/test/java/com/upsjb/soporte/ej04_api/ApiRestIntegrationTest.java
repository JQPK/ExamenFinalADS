package com.upsjb.soporte.ej04_api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.upsjb.soporte.PostgresIntegrationTestBase;
import com.upsjb.soporte.ej03_web.repository.SolicitudRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Ejercicio 04 - API RESTful, Idempotencia concurrente, Códigos HTTP e Integración MVC/API")
class ApiRestIntegrationTest extends PostgresIntegrationTestBase {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SolicitudRepository solicitudRepository;

    private static Long solicitudIdCreadaPorApi;
    private static String codigoCreadoPorApi;

    @Test
    @Order(1)
    @DisplayName("01. GET /api/clientes (200) y POST /api/clientes (201, 400 inválido, 409 duplicado con error estándar)")
    void endpointsClientesValidacionYDuplicidad() throws Exception {
        mockMvc.perform(get("/api/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(12))));

        String clienteValido = """
                {
                  "nombre": "Laboratorio Digital Ica S.A.C.",
                  "documento": "20609998877",
                  "correo": "ti@labdigital.pe",
                  "tipo": "CORPORATIVO"
                }
                """;
        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(clienteValido))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.documento").value("20609998877"));

        // Mismo documento -> 409 con estructura estandarizada (codigo, mensaje, fecha)
        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(clienteValido))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("DOCUMENTO_DUPLICADO"))
                .andExpect(jsonPath("$.mensaje", notNullValue()))
                .andExpect(jsonPath("$.fecha", notNullValue()));

        // Datos inválidos -> 400
        String clienteInvalido = """
                {
                  "nombre": "",
                  "documento": "123",
                  "correo": "no-es-correo",
                  "tipo": null
                }
                """;
        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(clienteInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACION_ENTRADA"))
                .andExpect(jsonPath("$.mensaje", notNullValue()))
                .andExpect(jsonPath("$.fecha", notNullValue()));
    }

    @Test
    @Order(2)
    @DisplayName("02. POST /api/solicitudes: idempotencia (201 primera, 200 repetición mismo ID, 409 otro contenido, 400 sin clave/cantidad inválida)")
    void postSolicitudesIdempotenciaYValidaciones() throws Exception {
        String payload = """
                {
                  "clienteId": 1,
                  "tipoServicio": "HARDWARE",
                  "cantidadEquipos": 6,
                  "prioridad": "CRITICA",
                  "descripcion": "Solicitud creada desde API REST"
                }
                """;

        // Sin encabezado Idempotency-Key -> 400
        mockMvc.perform(post("/api/solicitudes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("IDEMPOTENCY_KEY_OBLIGATORIA"));

        // Cantidad inválida (11) -> 400
        String payloadInvalido = """
                {
                  "clienteId": 1,
                  "tipoServicio": "HARDWARE",
                  "cantidadEquipos": 11,
                  "prioridad": "NORMAL"
                }
                """;
        mockMvc.perform(post("/api/solicitudes")
                        .header("Idempotency-Key", "clave-invalida-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACION_ENTRADA"));

        // 1ra petición válida -> 201 Created con cálculo automático Ej. 01 (S/ 554.50)
        long conteoAntes = solicitudRepository.count();
        MvcResult primera = mockMvc.perform(post("/api/solicitudes")
                        .header("Idempotency-Key", "api-demo-key-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("REGISTRADA"))
                .andExpect(jsonPath("$.version").value(0))
                .andExpect(jsonPath("$.costoTotal").value(554.50))
                .andReturn();

        JsonNode jsonPrimera = objectMapper.readTree(primera.getResponse().getContentAsString());
        solicitudIdCreadaPorApi = jsonPrimera.get("id").asLong();
        codigoCreadoPorApi = jsonPrimera.get("codigo").asText();

        // 2da petición con misma clave y mismo contenido -> 200 OK y mismo ID, sin duplicados
        mockMvc.perform(post("/api/solicitudes")
                        .header("Idempotency-Key", "api-demo-key-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(solicitudIdCreadaPorApi))
                .andExpect(jsonPath("$.codigo").value(codigoCreadoPorApi));

        assertThat(solicitudRepository.count()).isEqualTo(conteoAntes + 1);

        // 3ra petición con misma clave y contenido distinto -> 409 Conflict
        String payloadDistinto = """
                {
                  "clienteId": 1,
                  "tipoServicio": "HARDWARE",
                  "cantidadEquipos": 4,
                  "prioridad": "CRITICA",
                  "descripcion": "Solicitud creada desde API REST"
                }
                """;
        mockMvc.perform(post("/api/solicitudes")
                        .header("Idempotency-Key", "api-demo-key-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadDistinto))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("IDEMPOTENCY_KEY_CONFLICTO"))
                .andExpect(jsonPath("$.fecha", notNullValue()));
    }

    @Test
    @Order(3)
    @DisplayName("03. Control de duplicidad ante peticiones simultáneas con la misma Idempotency-Key")
    void idempotenciaAntePeticionesSimultaneas() throws Exception {
        int hilos = 5;
        long conteoInicial = solicitudRepository.count();
        String claveConcurrente = "concurrent-key-race-001";
        String payload = """
                {
                  "clienteId": 2,
                  "tipoServicio": "SOFTWARE",
                  "cantidadEquipos": 5,
                  "prioridad": "URGENTE",
                  "descripcion": "Prueba de carrera concurrente"
                }
                """;

        ExecutorService pool = Executors.newFixedThreadPool(hilos);
        CountDownLatch salida = new CountDownLatch(1);
        List<Future<MvcResult>> futuros = new ArrayList<>();

        for (int i = 0; i < hilos; i++) {
            futuros.add(pool.submit(() -> {
                salida.await();
                return mockMvc.perform(post("/api/solicitudes")
                                .header("Idempotency-Key", claveConcurrente)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                        .andReturn();
            }));
        }

        salida.countDown();
        int creadas201 = 0;
        int repetidas200 = 0;
        Set<Long> idsRetornados = new HashSet<>();

        for (Future<MvcResult> f : futuros) {
            MvcResult res = f.get();
            int status = res.getResponse().getStatus();
            if (status == 201) {
                creadas201++;
            } else if (status == 200) {
                repetidas200++;
            } else {
                throw new AssertionError("Estado HTTP inesperado en carrera idempotente: " + status
                        + " -> " + res.getResponse().getContentAsString());
            }
            JsonNode body = objectMapper.readTree(res.getResponse().getContentAsString());
            idsRetornados.add(body.get("id").asLong());
        }
        pool.shutdown();

        assertThat(creadas201).isEqualTo(1);
        assertThat(repetidas200).isEqualTo(hilos - 1);
        assertThat(idsRetornados).hasSize(1);
        assertThat(solicitudRepository.count()).isEqualTo(conteoInicial + 1);
    }

    @Test
    @Order(4)
    @DisplayName("04. GET detalle, 404 inexistente, PATCH transición válida/inválida, versión obsoleta (409) e historial")
    void transicionesVersionObsoletaYHistorial() throws Exception {
        // 404 en recurso inexistente
        mockMvc.perform(get("/api/solicitudes/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_NO_ENCONTRADA"))
                .andExpect(jsonPath("$.fecha", notNullValue()));

        // GET detalle con estado y versión
        mockMvc.perform(get("/api/solicitudes/{id}", solicitudIdCreadaPorApi))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(solicitudIdCreadaPorApi))
                .andExpect(jsonPath("$.estado").value("REGISTRADA"))
                .andExpect(jsonPath("$.version").value(0));

        // PATCH válido: REGISTRADA -> ASIGNADA (técnico 2 HARDWARE activo)
        String patchAsignar = """
                {
                  "estadoDestino": "ASIGNADA",
                  "version": 0,
                  "tecnicoId": 2
                }
                """;
        mockMvc.perform(patch("/api/solicitudes/{id}/estado", solicitudIdCreadaPorApi)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchAsignar))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ASIGNADA"))
                .andExpect(jsonPath("$.version").value(1))
                .andExpect(jsonPath("$.tecnicoId").value(2));

        // PATCH con versión obsoleta (version=0) -> 409 CONFLICTO_VERSION
        String patchObsoleto = """
                {
                  "estadoDestino": "EN_ATENCION",
                  "version": 0
                }
                """;
        mockMvc.perform(patch("/api/solicitudes/{id}/estado", solicitudIdCreadaPorApi)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchObsoleto))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("CONFLICTO_VERSION"));

        // PATCH con versión actual (version=1) pero salto inválido ASIGNADA -> RESUELTA -> 409
        String patchInvalido = """
                {
                  "estadoDestino": "RESUELTA",
                  "version": 1,
                  "diagnostico": "Salto ilegal"
                }
                """;
        mockMvc.perform(patch("/api/solicitudes/{id}/estado", solicitudIdCreadaPorApi)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchInvalido))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("TRANSICION_NO_PERMITIDA"));

        // GET historial cronológico -> 2 registros (REGISTRADA y REGISTRADA->ASIGNADA)
        mockMvc.perform(get("/api/solicitudes/{id}/historial", solicitudIdCreadaPorApi))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].estadoNuevo").value("REGISTRADA"))
                .andExpect(jsonPath("$[1].estadoAnterior").value("REGISTRADA"))
                .andExpect(jsonPath("$[1].estadoNuevo").value("ASIGNADA"));
    }

    @Test
    @Order(5)
    @DisplayName("05. GET /api/solicitudes (filtros y paginación), GET /api/dashboard e integración real MVC/API")
    void filtrosDashboardEIntegracionMvcApi() throws Exception {
        mockMvc.perform(get("/api/solicitudes")
                        .param("estado", "ASIGNADA")
                        .param("prioridad", "CRITICA")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamano").value(10))
                .andExpect(jsonPath("$.contenido", notNullValue()));

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSolicitudes", greaterThanOrEqualTo(62)))
                .andExpect(jsonPath("$.distribucionPorEstado.REGISTRADA", notNullValue()))
                .andExpect(jsonPath("$.ingresosResueltas", notNullValue()))
                .andExpect(jsonPath("$.cargaPorTecnico", hasSize(6)));

        // Comprobación real: el registro creado vía POST /api/solicitudes aparece en la vista web Thymeleaf
        mockMvc.perform(get("/solicitudes/{id}", solicitudIdCreadaPorApi))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(codigoCreadoPorApi)))
                .andExpect(content().string(containsString("Solicitud creada desde API REST")))
                .andExpect(content().string(containsString("554.50")));
    }
}
