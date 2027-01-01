package com.mascotas.api.repository;

import com.mascotas.api.model.entity.Usuario;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryUsuarioRepository implements UsuarioRepository {

    private final Map<Long, Usuario> usuarios = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong(0L);

    @Override
    public List<Usuario> findAll() { return new ArrayList<>(usuarios.values()); }

    @Override
    public Usuario save(Usuario usuario) {
        if (usuario.getId() == null) {
            usuario.setId(secuencia.incrementAndGet());
        }
        usuarios.put(usuario.getId(), usuario);
        return usuario;
    }

    @Override
    public Optional<Usuario> findById(Long id) {
        return Optional.ofNullable(usuarios.get(id));
    }

    @Override
    public boolean existsByCorreoElectronico(String correoElectronico) {
        return usuarios.values().stream()
                .anyMatch(u -> u.getCorreoElectronico().equalsIgnoreCase(correoElectronico));
    }
}
