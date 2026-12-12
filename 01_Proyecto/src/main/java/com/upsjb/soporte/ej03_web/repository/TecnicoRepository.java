package com.upsjb.soporte.ej03_web.repository;

import com.upsjb.soporte.ej03_web.entity.Tecnico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TecnicoRepository extends JpaRepository<Tecnico, Long> {

    // Query Method real #4: consulta de técnicos activos ordenados
    List<Tecnico> findByActivoTrueOrderByNombreAsc();

    List<Tecnico> findAllByOrderByNombreAsc();
}
