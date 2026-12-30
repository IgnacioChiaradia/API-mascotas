package com.mascotas.api.repository;

import com.mascotas.api.model.entity.Mascota;
import com.mascotas.api.model.entity.TipoMascota;

import java.util.List;
import java.util.Optional;

public interface MascotaRepository {

    List<Mascota> findAll();

    List<Mascota> findByDisponible(Boolean disponible);

    Mascota save(Mascota mascota);

    Optional<Mascota> findById(Long id);

    boolean existsById(Long id);

    Optional<Mascota> update(Long id, String nombre, TipoMascota tipoMascota, Integer edad, Boolean disponible);

    boolean deleteById(Long id);

    boolean adoptarSiEstaDisponible(Long mascotaId);
}
