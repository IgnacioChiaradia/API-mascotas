package com.mascotas.api.repository;

import com.mascotas.api.model.entity.Mascota;

import java.util.List;
import java.util.Optional;

public interface MascotaRepository {

    List<Mascota> findAll();

    List<Mascota> findByDisponible(Boolean disponible);

    Mascota save(Mascota mascota);

    Optional<Mascota> findById(Long id);

    void delete(Mascota mascota);

    /**
     * Comprueba y cambia la disponibilidad en una sola operación atómica: si dos personas
     * quieren adoptar a la misma mascota a la vez, solo una lo consigue.
     *
     * @return 1 si la mascota estaba disponible, 0 si no
     */
    int adoptarSiEstaDisponible(Long mascotaId);
}
