package com.mascotas.api.repository;

import com.mascotas.api.model.entity.TipoMascota;

import java.util.Optional;

public interface TipoMascotaRepository {
    Optional<TipoMascota> findById(Long id);
}
