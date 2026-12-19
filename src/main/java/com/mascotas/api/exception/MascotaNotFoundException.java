package com.mascotas.api.exception;

public class MascotaNotFoundException extends RuntimeException {

    private final Long mascotaId;

    public MascotaNotFoundException(Long mascotaId) {
        super("No se encontró la mascota solicitada");
        this.mascotaId = mascotaId;
    }
}
