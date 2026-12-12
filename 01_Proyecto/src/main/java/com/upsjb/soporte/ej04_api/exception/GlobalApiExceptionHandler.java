package com.upsjb.soporte.ej04_api.exception;

import com.upsjb.soporte.ej01_calculo.ValidacionNegocioException;
import com.upsjb.soporte.ej02_patrones.state.TransicionNoPermitidaException;
import com.upsjb.soporte.ej03_web.exception.ConflictoNegocioException;
import com.upsjb.soporte.ej03_web.exception.RecursoNoEncontradoException;
import com.upsjb.soporte.ej04_api.dto.ErrorApiResponse;
import jakarta.persistence.OptimisticLockException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

/**
 * Manejo global de excepciones para todos los endpoints de {@code /api/**}.
 * Estandariza las respuestas de error con {@code codigo}, {@code mensaje} y {@code fecha},
 * devolviendo los códigos HTTP 400, 404 y 409 según el tipo de fallo.
 */
@RestControllerAdvice(basePackages = "com.upsjb.soporte.ej04_api")
public class GlobalApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorApiResponse> manejarValidacionBean(MethodArgumentNotValidException ex) {
        String detalle = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorApiResponse.of("VALIDACION_ENTRADA", detalle));
    }

    @ExceptionHandler(ValidacionNegocioException.class)
    public ResponseEntity<ErrorApiResponse> manejarValidacionNegocio(ValidacionNegocioException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorApiResponse.of(ex.getCodigo(), ex.getMessage()));
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingRequestHeaderException.class
    })
    public ResponseEntity<ErrorApiResponse> manejarPeticionInvalida(Exception ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorApiResponse.of("SOLICITUD_INVALIDA", "Formato o parámetro de entrada inválido: " + ex.getMessage()));
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorApiResponse> manejarNoEncontrado(RecursoNoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorApiResponse.of(ex.getCodigo(), ex.getMessage()));
    }

    @ExceptionHandler(ConflictoNegocioException.class)
    public ResponseEntity<ErrorApiResponse> manejarConflictoNegocio(ConflictoNegocioException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorApiResponse.of(ex.getCodigo(), ex.getMessage()));
    }

    @ExceptionHandler(TransicionNoPermitidaException.class)
    public ResponseEntity<ErrorApiResponse> manejarTransicionNoPermitida(TransicionNoPermitidaException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorApiResponse.of(ex.getCodigo(), ex.getMessage()));
    }

    @ExceptionHandler({ObjectOptimisticLockingFailureException.class, OptimisticLockException.class})
    public ResponseEntity<ErrorApiResponse> manejarBloqueoOptimista(Exception ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorApiResponse.of(
                        "CONFLICTO_VERSION",
                        "La solicitud fue modificada concurrentemente por otra transacción. Consulte la versión vigente."
                ));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorApiResponse> manejarIntegridadDatos(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorApiResponse.of(
                        "CONFLICTO_INTEGRIDAD",
                        "La operación viola una restricción de unicidad o integridad referencial."
                ));
    }
}
