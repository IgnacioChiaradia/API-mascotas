package com.mascotas.api.exception;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String BASE_TYPE = "https://turnos-api.dev/errores/";

    /**
     * 400 Bad Request: Sobreescribo el manejo por defecto de @Valid para detallar
     * qué campo falló y cuál fue el motivo.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errores.putIfAbsent(
                    error.getField(),
                    error.getDefaultMessage() != null ? error.getDefaultMessage() : "Valor inválido"
            );
        }

        ProblemDetail problem = ex.getBody();
        problem.setTitle("Datos inválidos");
        problem.setDetail("El request tiene " + errores.size() + " campo(s) con errores");
        problem.setType(URI.create(BASE_TYPE + "datos-invalidos"));
        problem.setProperty("errores", errores);
        problem.setProperty("timestamp", Instant.now());

        return handleExceptionInternal(ex, problem, headers, status, request);
    }

}
