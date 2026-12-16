package com.mascotas.api.service;

import com.mascotas.api.model.MascotaDTO;
import com.mascotas.api.repository.MascotaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MascotaService {

    private final MascotaRepository repository;

    public MascotaService(MascotaRepository repository) {this.repository = repository; }

    public List<MascotaDTO> listar() {
        return repository.findAll().stream()
                .map(MascotaDTO::fromEntity)
                .toList();
    }

    public List<MascotaDTO> listar(Boolean disponible) {
        if (disponible == null) {
            return listar();
        }
        return repository.findByDisponible(disponible).stream()
                .map(MascotaDTO::fromEntity)
                .toList();
    }



}
