package com.mascotas.api.model.dto;

import com.mascotas.api.model.entity.Adopcion;

import java.time.LocalDate;

public record AdopcionDTO(
        Long id,
        Long mascotaId,
        String nombreMascota,
        Long usuarioId,
        String nombreUsuario,
        LocalDate fechaAdopcion
) {
    public static AdopcionDTO fromEntity(Adopcion adopcion) {
        return new AdopcionDTO(
                adopcion.getId(),
                adopcion.getMascota().getId(),
                adopcion.getMascota().getNombre(),
                adopcion.getUsuario().getId(),
                adopcion.getUsuario().getNombre(),
                adopcion.getFechaAdopcion()
        );
    }
}
