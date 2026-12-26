package com.mascotas.api.model.dto;

import com.mascotas.api.model.entity.Usuario;

public record UsuarioDTO(
        Long id,
        String nombre,
        String correoElectronico,
        String telefono
) {
    public static UsuarioDTO fromEntity(Usuario usuario) {
        return new UsuarioDTO(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreoElectronico(),
                usuario.getTelefono()
        );
    }
}
