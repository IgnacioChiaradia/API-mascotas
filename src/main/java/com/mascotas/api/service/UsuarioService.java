package com.mascotas.api.service;

import com.mascotas.api.exception.CorreoDuplicadoException;
import com.mascotas.api.model.dto.RegistrarUsuarioDTO;
import com.mascotas.api.model.dto.UsuarioDTO;
import com.mascotas.api.model.entity.Usuario;
import com.mascotas.api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.repository = usuarioRepository;
    }

    public List<UsuarioDTO> listar(){
        return repository
                .findAll()
                .stream()
                .map(UsuarioDTO::fromEntity)
                .toList();
    }

    public UsuarioDTO registrarUsuario(RegistrarUsuarioDTO registrarUsuarioDTO){
        String correoNormalizado = registrarUsuarioDTO.correoElectronico().trim().toLowerCase();

        if(repository.existsByCorreoElectronico(correoNormalizado)){
            throw new CorreoDuplicadoException();
        }

        Usuario nuevoUsuario = new Usuario(null, registrarUsuarioDTO.nombre().trim(),
                correoNormalizado,
                registrarUsuarioDTO.telefono().trim());

        Usuario usuarioGuardado = repository.save(nuevoUsuario);
        return UsuarioDTO.fromEntity(usuarioGuardado);
    }
}
