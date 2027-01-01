package com.mascotas.api.repository;

import com.mascotas.api.model.entity.Adopcion;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.JpaRepository;

@Primary
public interface JpaAdopcionRepository extends JpaRepository<Adopcion, Long>, AdopcionRepository {
}
