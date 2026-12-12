package com.upsjb.soporte.ej04_api.controller;

import com.upsjb.soporte.ej03_web.dto.ClienteDto;
import com.upsjb.soporte.ej03_web.dto.ClienteFormDto;
import com.upsjb.soporte.ej03_web.service.ClienteService;
import com.upsjb.soporte.ej04_api.dto.ClienteApiCreateRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteRestController {

    private final ClienteService clienteService;

    public ClienteRestController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public ResponseEntity<List<ClienteDto>> listar() {
        return ResponseEntity.ok(clienteService.listarTodos());
    }

    @PostMapping
    public ResponseEntity<ClienteDto> crear(@Valid @RequestBody ClienteApiCreateRequest request) {
        ClienteDto creado = clienteService.crear(new ClienteFormDto(
                request.nombre(),
                request.documento(),
                request.correo(),
                request.tipo()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }
}
