package com.mascotas.api.repository;

import com.mascotas.api.model.entity.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository {

    List<Usuario> findAll();

    Usuario save(Usuario usuario);

    Optional<Usuario> findById(Long id);

    boolean existsByCorreoElectronico(String correoElectronico);
}
