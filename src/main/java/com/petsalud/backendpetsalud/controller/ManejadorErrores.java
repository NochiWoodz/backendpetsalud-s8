package com.petsalud.backendpetsalud.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.format.DateTimeParseException;

/**
 * Traduce las excepciones de dominio a respuestas HTTP coherentes con el contrato OpenAPI
 * (RFC 7807, application/problem+json) en lugar de un 500 generico:
 * <ul>
 *   <li>IllegalArgumentException / DateTimeParseException -> 400 (dato invalido o recurso inexistente)</li>
 *   <li>IllegalStateException -> 409 (la operacion contradice el estado actual del recurso)</li>
 * </ul>
 */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler({IllegalArgumentException.class, DateTimeParseException.class})
    public ProblemDetail solicitudInvalida(RuntimeException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problema.setTitle("Solicitud invalida");
        return problema;
    }

    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail conflicto(IllegalStateException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problema.setTitle("Conflicto con el estado del recurso");
        return problema;
    }
}
