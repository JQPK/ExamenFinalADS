package com.upsjb.soporte.ej03_web.service;

import com.upsjb.soporte.ej01_calculo.TipoServicio;
import com.upsjb.soporte.ej03_web.dto.TecnicoDto;
import com.upsjb.soporte.ej03_web.dto.TecnicoFormDto;
import com.upsjb.soporte.ej03_web.entity.Tecnico;
import com.upsjb.soporte.ej03_web.exception.ConflictoNegocioException;
import com.upsjb.soporte.ej03_web.exception.RecursoNoEncontradoException;
import com.upsjb.soporte.ej03_web.repository.SolicitudRepository;
import com.upsjb.soporte.ej03_web.repository.TecnicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TecnicoService {

    private final TecnicoRepository tecnicoRepository;
    private final SolicitudRepository solicitudRepository;

    public TecnicoService(TecnicoRepository tecnicoRepository, SolicitudRepository solicitudRepository) {
        this.tecnicoRepository = tecnicoRepository;
        this.solicitudRepository = solicitudRepository;
    }

    @Transactional(readOnly = true)
    public List<TecnicoDto> listarTodos() {
        return tecnicoRepository.findAllByOrderByNombreAsc()
                .stream()
                .map(TecnicoDto::desdeEntidad)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TecnicoDto> listarActivos() {
        return tecnicoRepository.findByActivoTrueOrderByNombreAsc()
                .stream()
                .map(TecnicoDto::desdeEntidad)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TecnicoDto> listarActivosCompatibles(TipoServicio tipoServicio) {
        return tecnicoRepository.findByActivoTrueOrderByNombreAsc()
                .stream()
                .filter(t -> t.esCompatibleCon(tipoServicio))
                .map(TecnicoDto::desdeEntidad)
                .toList();
    }

    @Transactional(readOnly = true)
    public TecnicoDto buscarPorId(Long id) {
        return TecnicoDto.desdeEntidad(obtenerEntidad(id));
    }

    @Transactional
    public TecnicoDto crear(TecnicoFormDto form) {
        Tecnico tecnico = new Tecnico();
        tecnico.setNombre(form.getNombre().trim());
        tecnico.setEspecialidad(form.getEspecialidad());
        tecnico.setActivo(form.isActivo());
        return TecnicoDto.desdeEntidad(tecnicoRepository.saveAndFlush(tecnico));
    }

    @Transactional
    public TecnicoDto actualizar(Long id, TecnicoFormDto form) {
        Tecnico tecnico = obtenerEntidad(id);
        tecnico.setNombre(form.getNombre().trim());
        tecnico.setEspecialidad(form.getEspecialidad());
        tecnico.setActivo(form.isActivo());
        return TecnicoDto.desdeEntidad(tecnicoRepository.saveAndFlush(tecnico));
    }

    @Transactional
    public void eliminar(Long id) {
        Tecnico tecnico = obtenerEntidad(id);
        if (solicitudRepository.existsByTecnicoId(id)) {
            throw new ConflictoNegocioException(
                    "TECNICO_CON_SOLICITUDES",
                    "No se puede eliminar al técnico '" + tecnico.getNombre()
                            + "' porque tiene solicitudes vinculadas."
            );
        }
        tecnicoRepository.delete(tecnico);
    }

    public Tecnico obtenerEntidad(Long id) {
        return tecnicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "TECNICO_NO_ENCONTRADO",
                        "No se encontró el técnico con ID: " + id
                ));
    }
}
