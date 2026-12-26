package com.mascotas.api.repository;

import com.mascotas.api.model.entity.Mascota;
import com.mascotas.api.model.entity.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository {
    Usuario save(Usuario usuario);

    Optional<Usuario> findById(Long id);

    boolean existByCorreoElectronico(String correoElectronico);
}
