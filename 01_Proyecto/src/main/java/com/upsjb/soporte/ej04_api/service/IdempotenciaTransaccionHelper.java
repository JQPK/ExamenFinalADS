package com.upsjb.soporte.ej04_api.service;

import com.upsjb.soporte.ej03_web.dto.SolicitudCrearDto;
import com.upsjb.soporte.ej03_web.dto.SolicitudDto;
import com.upsjb.soporte.ej03_web.entity.RegistroIdempotencia;
import com.upsjb.soporte.ej03_web.repository.RegistroIdempotenciaRepository;
import com.upsjb.soporte.ej03_web.service.SolicitudService;
import com.upsjb.soporte.ej04_api.dto.SolicitudApiCreateRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Componente auxiliar con transacciones {@code REQUIRES_NEW} para aislar
 * colisiones por restricción única de {@code Idempotency-Key} en escenarios concurrentes.
 */
@Component
public class IdempotenciaTransaccionHelper {

    private final SolicitudService solicitudService;
    private final RegistroIdempotenciaRepository registroIdempotenciaRepository;

    public IdempotenciaTransaccionHelper(
            SolicitudService solicitudService,
            RegistroIdempotenciaRepository registroIdempotenciaRepository
    ) {
        this.solicitudService = solicitudService;
        this.registroIdempotenciaRepository = registroIdempotenciaRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public Optional<RegistroIdempotencia> buscarConfirmado(String clave) {
        return registroIdempotenciaRepository.findByClave(clave);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public SolicitudDto crearSolicitudYRegistrarClave(
            String clave,
            String payloadHash,
            SolicitudApiCreateRequest request
    ) {
        SolicitudDto creada = solicitudService.registrar(new SolicitudCrearDto(
                request.clienteId(),
                request.tipoServicio(),
                request.cantidadEquipos(),
                request.prioridad(),
                request.descripcion()
        ));

        // Si otra petición simultánea ganó la carrera con la misma clave, la restricción UNIQUE
        // lanzará DataIntegrityViolationException y revertirá también la solicitud creada aquí.
        RegistroIdempotencia registro = new RegistroIdempotencia(clave, payloadHash, creada.id());
        registroIdempotenciaRepository.saveAndFlush(registro);
        return creada;
    }
}
