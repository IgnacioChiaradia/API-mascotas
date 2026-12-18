package com.mascotas.api.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegistroMascotaDTO(

        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotNull(message = "El tipo de mascota es obligatorio")
        TipoMascota tipoMascota,

        @NotNull(message = "La edad es obligatoria")
        @Min(value = 0, message = "La edad debe ser mayor a 0")
        Integer edad
) {}
