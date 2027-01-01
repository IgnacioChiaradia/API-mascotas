package com.mascotas.api.repository;

import com.mascotas.api.model.entity.Usuario;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.JpaRepository;

@Primary
public interface JpaUsuarioRepository extends JpaRepository<Usuario, Long>, UsuarioRepository {
}
