package com.mascotas.api.exception;

public class CorreoDuplicadoException extends RuntimeException{

    public CorreoDuplicadoException() {
        super("El correo ya existe");
    }

}
