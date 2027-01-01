package com.mascotas.api.service;

import com.mascotas.api.exception.MascotaNoDisponibleException;
import com.mascotas.api.exception.MascotaNotFoundException;
import com.mascotas.api.exception.UsuarioNotFoundException;
import com.mascotas.api.model.dto.AdopcionDTO;
import com.mascotas.api.model.entity.Adopcion;
import com.mascotas.api.model.entity.Mascota;
import com.mascotas.api.model.entity.Usuario;
import com.mascotas.api.repository.AdopcionRepository;
import com.mascotas.api.repository.MascotaRepository;
import com.mascotas.api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class AdopcionService {
    private final MascotaRepository mascotaRepository;
    private final UsuarioRepository usuarioRepository;
    private final AdopcionRepository adopcionRepository;

    public AdopcionService(MascotaRepository mascotaRepository,
                           UsuarioRepository usuarioRepository,
                           AdopcionRepository adopcionRepository) {
        this.mascotaRepository = mascotaRepository;
        this.usuarioRepository = usuarioRepository;
        this.adopcionRepository = adopcionRepository;
    }

    @Transactional
    public AdopcionDTO registrarAdopcion(Long mascotaId, Long usuarioId) {
        Mascota mascota = mascotaRepository.findById(mascotaId)
                .orElseThrow(() -> new MascotaNotFoundException(mascotaId));

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new UsuarioNotFoundException(usuarioId));

        int mascotasAdoptadas = mascotaRepository.adoptarSiEstaDisponible(mascotaId);
        if (mascotasAdoptadas == 0) {
            throw new MascotaNoDisponibleException();
        }

        Adopcion nuevaAdopcion = new Adopcion(
                null,
                mascota,
                usuario,
                LocalDate.now()
        );

        Adopcion guardada = adopcionRepository.save(nuevaAdopcion);
        return AdopcionDTO.fromEntity(guardada);
    }
}
