package com.upsjb.soporte.ej03_web.repository;

import com.upsjb.soporte.ej03_web.entity.RegistroIdempotencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RegistroIdempotenciaRepository extends JpaRepository<RegistroIdempotencia, Long> {

    Optional<RegistroIdempotencia> findByClave(String clave);

    void deleteBySolicitudId(Long solicitudId);
}
