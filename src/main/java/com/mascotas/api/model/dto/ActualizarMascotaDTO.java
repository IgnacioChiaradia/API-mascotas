package com.mascotas.api.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ActualizarMascotaDTO (
    @NotBlank(message = "El nombre es obligatorio")
    String nombre,

    @NotNull(message = "El ID del tipo de mascota es obligatorio")
    Long tipoMascotaId,

    @NotNull(message = "La edad es obligatoria")
    @Min(value = 0, message = "La edad no puede ser negativa")
    Integer edad,

    @NotNull(message = "El estado de disponibilidad es obligatorio")
    Boolean disponible
) {

}
