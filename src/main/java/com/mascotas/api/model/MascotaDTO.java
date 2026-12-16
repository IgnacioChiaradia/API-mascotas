package com.mascotas.api.model;

public record MascotaDTO (
        Long id,
        String nombre,
        TipoMascota tipoMascota,
        Integer edad,
        Boolean disponible
) {
    public static MascotaDTO fromEntity(Mascota mascota) {
        return new MascotaDTO(
                mascota.getId(),
                mascota.getNombre(),
                mascota.getTipoMascota(),
                mascota.getEdad(),
                mascota.getDisponible()
        );
    }
}
