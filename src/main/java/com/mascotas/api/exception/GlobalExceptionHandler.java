package com.mascotas.api.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String BASE_TYPE = "https://mascotas.com/errores/";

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

    @ExceptionHandler(MascotaNotFoundException.class)
    public ProblemDetail mascotaNoEncontrada(MascotaNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Mascota no encontrada");
        problem.setType(URI.create(BASE_TYPE + "mascota-no-encontrada"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    /**
     * 400 Bad Request: Cuando una regla de negocio o dato recibido no es válido
     * (por ejemplo, un tipo de mascota inexistente).
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Argumento inválido");
        problem.setType(URI.create(BASE_TYPE + "argumento-invalido"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    @ExceptionHandler(UsuarioNotFoundException.class)
    public ProblemDetail usuarioNoEncontrada(UsuarioNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Usuario no encontrado");
        problem.setType(URI.create(BASE_TYPE + "usuario-no-encontrado"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    @ExceptionHandler(MascotaNoDisponibleException.class)
    public ProblemDetail handleMascotaNoDisponible(MascotaNoDisponibleException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Mascota no disponible");
        problem.setType(URI.create(BASE_TYPE + "mascota-no-disponible"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    /**
     * 409 Conflict: la base de datos rechaza la operación por una restricción
     * (por ejemplo, borrar una mascota que tiene adopciones registradas).
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleIntegridadDeDatos(DataIntegrityViolationException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "La operación entra en conflicto con otros datos registrados");
        problem.setTitle("Conflicto de datos");
        problem.setType(URI.create(BASE_TYPE + "conflicto-de-datos"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    @ExceptionHandler(CorreoDuplicadoException.class)
    public ProblemDetail handleCorreoDuplicado(CorreoDuplicadoException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("El correo ya existe");
        problem.setType(URI.create(BASE_TYPE + "correo-existe"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}
