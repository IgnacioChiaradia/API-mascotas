package com.mascotas.api.repository;

import com.mascotas.api.model.entity.Adopcion;

import java.util.List;
import java.util.Optional;

public interface AdopcionRepository {

    Adopcion save(Adopcion adopcion);

    List<Adopcion> findAll();

    Optional<Adopcion> findById(Long id);
}
