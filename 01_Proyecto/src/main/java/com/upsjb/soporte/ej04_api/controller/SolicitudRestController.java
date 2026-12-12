package com.upsjb.soporte.ej04_api.controller;

import com.upsjb.soporte.ej01_calculo.Prioridad;
import com.upsjb.soporte.ej02_patrones.state.EstadoSolicitud;
import com.upsjb.soporte.ej03_web.dto.CambioEstadoDto;
import com.upsjb.soporte.ej03_web.dto.FiltroSolicitudDto;
import com.upsjb.soporte.ej03_web.dto.HistorialEstadoDto;
import com.upsjb.soporte.ej03_web.dto.SolicitudDto;
import com.upsjb.soporte.ej03_web.service.SolicitudService;
import com.upsjb.soporte.ej04_api.dto.PaginaApiResponse;
import com.upsjb.soporte.ej04_api.dto.ResultadoIdempotencia;
import com.upsjb.soporte.ej04_api.dto.SolicitudApiCreateRequest;
import com.upsjb.soporte.ej04_api.dto.SolicitudEstadoApiPatchRequest;
import com.upsjb.soporte.ej04_api.service.IdempotenciaSolicitudService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudRestController {

    private final SolicitudService solicitudService;
    private final IdempotenciaSolicitudService idempotenciaSolicitudService;

    public SolicitudRestController(
            SolicitudService solicitudService,
            IdempotenciaSolicitudService idempotenciaSolicitudService
    ) {
        this.solicitudService = solicitudService;
        this.idempotenciaSolicitudService = idempotenciaSolicitudService;
    }

    @GetMapping
    public ResponseEntity<PaginaApiResponse<SolicitudDto>> listar(
            @RequestParam(required = false) EstadoSolicitud estado,
            @RequestParam(required = false) Prioridad prioridad,
            @RequestParam(required = false) Long tecnicoId,
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        FiltroSolicitudDto filtro = new FiltroSolicitudDto();
        filtro.setEstado(estado);
        filtro.setPrioridad(prioridad);
        filtro.setTecnicoId(tecnicoId);
        filtro.setClienteId(clienteId);
        filtro.setFechaDesde(fechaDesde);
        filtro.setFechaHasta(fechaHasta);

        Page<SolicitudDto> resultado = solicitudService.buscarPaginado(filtro, page, size);
        return ResponseEntity.ok(PaginaApiResponse.desdePage(resultado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SolicitudDto> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(solicitudService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<SolicitudDto> crear(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody SolicitudApiCreateRequest request
    ) {
        ResultadoIdempotencia resultado = idempotenciaSolicitudService.registrarConIdempotencia(
                idempotencyKey,
                request
        );
        HttpStatus status = resultado.creada() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(resultado.solicitud());
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<SolicitudDto> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody SolicitudEstadoApiPatchRequest request
    ) {
        SolicitudDto actualizada = solicitudService.cambiarEstado(
                id,
                new CambioEstadoDto(
                        request.estadoDestino(),
                        request.version(),
                        request.tecnicoId(),
                        request.resolverDetalleEfectivo()
                )
        );
        return ResponseEntity.ok(actualizada);
    }

    @GetMapping("/{id}/historial")
    public ResponseEntity<List<HistorialEstadoDto>> obtenerHistorial(@PathVariable Long id) {
        return ResponseEntity.ok(solicitudService.obtenerHistorial(id));
    }
}
