package com.mascotas.api.repository;

import com.mascotas.api.model.entity.Usuario;

import java.util.Optional;

public interface UsuarioRepository {
    Usuario save(Usuario usuario);

    Optional<Usuario> findById(Long id);

    boolean existByCorreoElectronico(String correoElectronico);
}
