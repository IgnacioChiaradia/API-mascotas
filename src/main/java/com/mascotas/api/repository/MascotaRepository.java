package com.mascotas.api.repository;

import com.mascotas.api.model.Mascota;

import java.util.List;
import java.util.Optional;

public interface MascotaRepository {

    List<Mascota> findAll();

    List<Mascota> findByDisponible(Boolean disponible);

    Mascota save(Mascota mascota);

    Optional<Mascota> findById(Long id);

    boolean existsById(Long id);

    boolean deleteById(Long id);
}
