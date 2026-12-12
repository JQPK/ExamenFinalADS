package com.upsjb.soporte.ej03_web.service;

import com.upsjb.soporte.ej03_web.dto.ClienteDto;
import com.upsjb.soporte.ej03_web.dto.ClienteFormDto;
import com.upsjb.soporte.ej03_web.entity.Cliente;
import com.upsjb.soporte.ej03_web.exception.ConflictoNegocioException;
import com.upsjb.soporte.ej03_web.exception.RecursoNoEncontradoException;
import com.upsjb.soporte.ej03_web.repository.ClienteRepository;
import com.upsjb.soporte.ej03_web.repository.SolicitudRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final SolicitudRepository solicitudRepository;

    public ClienteService(ClienteRepository clienteRepository, SolicitudRepository solicitudRepository) {
        this.clienteRepository = clienteRepository;
        this.solicitudRepository = solicitudRepository;
    }

    @Transactional(readOnly = true)
    public List<ClienteDto> listarTodos() {
        return clienteRepository.findAllByOrderByNombreAsc()
                .stream()
                .map(ClienteDto::desdeEntidad)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClienteDto buscarPorId(Long id) {
        return ClienteDto.desdeEntidad(obtenerEntidad(id));
    }

    @Transactional
    public ClienteDto crear(ClienteFormDto form) {
        String documento = form.getDocumento().trim();
        if (clienteRepository.existsByDocumento(documento)) {
            throw new ConflictoNegocioException(
                    "DOCUMENTO_DUPLICADO",
                    "Ya existe un cliente registrado con el documento: " + documento
            );
        }
        Cliente cliente = new Cliente();
        cliente.setNombre(form.getNombre().trim());
        cliente.setDocumento(documento);
        cliente.setCorreo(form.getCorreo().trim().toLowerCase());
        cliente.setTipo(form.getTipo());
        return ClienteDto.desdeEntidad(clienteRepository.saveAndFlush(cliente));
    }

    @Transactional
    public ClienteDto actualizar(Long id, ClienteFormDto form) {
        Cliente cliente = obtenerEntidad(id);
        String documento = form.getDocumento().trim();
        if (clienteRepository.existsByDocumentoAndIdNot(documento, id)) {
            throw new ConflictoNegocioException(
                    "DOCUMENTO_DUPLICADO",
                    "Otro cliente ya se encuentra registrado con el documento: " + documento
            );
        }
        cliente.setNombre(form.getNombre().trim());
        cliente.setDocumento(documento);
        cliente.setCorreo(form.getCorreo().trim().toLowerCase());
        cliente.setTipo(form.getTipo());
        return ClienteDto.desdeEntidad(clienteRepository.saveAndFlush(cliente));
    }

    @Transactional
    public void eliminar(Long id) {
        Cliente cliente = obtenerEntidad(id);
        if (solicitudRepository.existsByClienteId(id)) {
            throw new ConflictoNegocioException(
                    "CLIENTE_CON_SOLICITUDES",
                    "No se puede eliminar el cliente '" + cliente.getNombre()
                            + "' porque tiene solicitudes vinculadas."
            );
        }
        clienteRepository.delete(cliente);
    }

    public Cliente obtenerEntidad(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "CLIENTE_NO_ENCONTRADO",
                        "No se encontró el cliente con ID: " + id
                ));
    }
}
