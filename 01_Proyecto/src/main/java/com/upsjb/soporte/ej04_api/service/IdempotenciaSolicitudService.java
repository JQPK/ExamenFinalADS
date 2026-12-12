package com.upsjb.soporte.ej04_api.service;

import com.upsjb.soporte.ej01_calculo.ValidacionNegocioException;
import com.upsjb.soporte.ej03_web.dto.SolicitudDto;
import com.upsjb.soporte.ej03_web.entity.RegistroIdempotencia;
import com.upsjb.soporte.ej03_web.exception.ConflictoNegocioException;
import com.upsjb.soporte.ej03_web.service.SolicitudService;
import com.upsjb.soporte.ej04_api.dto.ResultadoIdempotencia;
import com.upsjb.soporte.ej04_api.dto.SolicitudApiCreateRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;

/**
 * Servicio de idempotencia persistente para {@code POST /api/solicitudes}.
 * <ul>
 *   <li>Primera petición válida -> crea solicitud y devuelve {@code creada = true} (HTTP 201).</li>
 *   <li>Repetición con misma clave y mismo payload normalizado -> devuelve el mismo ID con {@code creada = false} (HTTP 200).</li>
 *   <li>Misma clave con contenido diferente -> lanza {@link ConflictoNegocioException} (HTTP 409).</li>
 *   <li>Peticiones simultáneas con misma clave -> la restricción UNIQUE en PostgreSQL evita duplicados
 *       y resuelve el ganador/repetición consultando el registro confirmado en una transacción independiente.</li>
 * </ul>
 */
@Service
public class IdempotenciaSolicitudService {

    private final IdempotenciaTransaccionHelper transaccionHelper;
    private final SolicitudService solicitudService;

    public IdempotenciaSolicitudService(
            IdempotenciaTransaccionHelper transaccionHelper,
            SolicitudService solicitudService
    ) {
        this.transaccionHelper = transaccionHelper;
        this.solicitudService = solicitudService;
    }

    public ResultadoIdempotencia registrarConIdempotencia(
            String idempotencyKey,
            SolicitudApiCreateRequest request
    ) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new ValidacionNegocioException(
                    "IDEMPOTENCY_KEY_OBLIGATORIA",
                    "El encabezado 'Idempotency-Key' es obligatorio para registrar solicitudes."
            );
        }
        String clave = idempotencyKey.trim();
        if (clave.length() > 120) {
            throw new ValidacionNegocioException(
                    "IDEMPOTENCY_KEY_INVALIDA",
                    "El encabezado 'Idempotency-Key' no debe superar los 120 caracteres."
            );
        }

        String payloadHash = calcularHuellaNormalizada(request);

        Optional<RegistroIdempotencia> existente = transaccionHelper.buscarConfirmado(clave);
        if (existente.isPresent()) {
            return resolverExistente(existente.get(), payloadHash);
        }

        try {
            SolicitudDto creada = transaccionHelper.crearSolicitudYRegistrarClave(clave, payloadHash, request);
            return new ResultadoIdempotencia(creada, true);
        } catch (DataIntegrityViolationException colisionConcurrente) {
            // Otra petición concurrente confirmó primero la misma clave: leer registro confirmado en transacción limpia
            RegistroIdempotencia confirmado = transaccionHelper.buscarConfirmado(clave)
                    .orElseThrow(() -> colisionConcurrente);
            return resolverExistente(confirmado, payloadHash);
        }
    }

    private ResultadoIdempotencia resolverExistente(RegistroIdempotencia registro, String payloadHashActual) {
        if (!registro.getPayloadHash().equals(payloadHashActual)) {
            throw new ConflictoNegocioException(
                    "IDEMPOTENCY_KEY_CONFLICTO",
                    "La clave de idempotencia '" + registro.getClave()
                            + "' ya fue utilizada anteriormente con un contenido diferente."
            );
        }
        SolicitudDto existente = solicitudService.buscarPorId(registro.getSolicitudId());
        return new ResultadoIdempotencia(existente, false);
    }

    private String calcularHuellaNormalizada(SolicitudApiCreateRequest req) {
        String descNormalizada = req.descripcion() == null ? "" : req.descripcion().trim();
        String canonico = String.format(
                "clienteId=%s|tipoServicio=%s|cantidadEquipos=%s|prioridad=%s|descripcion=%s",
                req.clienteId(),
                req.tipoServicio(),
                req.cantidadEquipos(),
                req.prioridad(),
                descNormalizada
        );
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(canonico.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 no disponible", e);
        }
    }
}
