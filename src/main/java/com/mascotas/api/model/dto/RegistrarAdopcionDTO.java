package com.mascotas.api.model.dto;

import jakarta.validation.constraints.NotNull;

public record RegistrarAdopcionDTO (
        @NotNull(message = "El ID de la mascota es obligatorio")
        Long mascotaId,

        @NotNull(message = "El ID del usuario adoptante es obligatorio")
        Long usuarioId
) {}
