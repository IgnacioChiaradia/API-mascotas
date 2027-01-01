package com.mascotas.api.repository;

import com.mascotas.api.model.entity.TipoMascota;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.JpaRepository;

@Primary
public interface JpaTipoMascotaRepository extends JpaRepository<TipoMascota, Long>, TipoMascotaRepository {
}
