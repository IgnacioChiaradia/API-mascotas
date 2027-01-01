package com.mascotas.api.repository;

import com.mascotas.api.model.entity.Mascota;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Implementación que se inyecta por defecto (@Primary). Para usar la versión en memoria hay que
 * pedirla por su nombre de bean: @Qualifier("inMemoryMascotaRepository").
 */
@Primary
public interface JpaMascotaRepository extends JpaRepository<Mascota, Long>, MascotaRepository {

    // El EntityGraph trae el tipo en la misma consulta y evita el problema N+1
    @Override
    @EntityGraph(attributePaths = "tipoMascota")
    List<Mascota> findAll();

    @Override
    @EntityGraph(attributePaths = "tipoMascota")
    List<Mascota> findByDisponible(Boolean disponible);

    @Override
    @Modifying
    @Query("update Mascota m set m.disponible = false where m.id = :id and m.disponible = true")
    int adoptarSiEstaDisponible(@Param("id") Long mascotaId);
}
