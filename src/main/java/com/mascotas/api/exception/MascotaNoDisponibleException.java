package com.mascotas.api.exception;

public class MascotaNoDisponibleException extends RuntimeException {
    public MascotaNoDisponibleException() {
        super("La mascota solicitada ya no se encuentra disponible para adopcion");
    }
}
