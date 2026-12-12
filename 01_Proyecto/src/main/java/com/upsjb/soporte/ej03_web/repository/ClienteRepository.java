package com.upsjb.soporte.ej03_web.repository;

import com.upsjb.soporte.ej03_web.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    // Query Method real #1: validación de documento único al crear
    boolean existsByDocumento(String documento);

    // Query Method real #2: validación de documento único al editar
    boolean existsByDocumentoAndIdNot(String documento, Long id);

    // Query Method real #3: listado ordenado alfabéticamente
    List<Cliente> findAllByOrderByNombreAsc();
}
