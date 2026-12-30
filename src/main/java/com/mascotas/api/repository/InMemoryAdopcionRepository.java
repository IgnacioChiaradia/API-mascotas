package com.mascotas.api.repository;

import com.mascotas.api.model.entity.Adopcion;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryAdopcionRepository implements AdopcionRepository {
    private final Map<Long, Adopcion> adopciones = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong(0L);

    @Override
    public Adopcion save(Adopcion adopcion) {
        if (adopcion.getId() == null) {
            adopcion.setId(secuencia.incrementAndGet());
        }
        adopciones.put(adopcion.getId(), adopcion);
        return adopcion;
    }

    @Override
    public List<Adopcion> findAll() { return List.copyOf(adopciones.values()); }

    @Override
    public Optional<Adopcion> findById(Long id) { return Optional.ofNullable(adopciones.get(id)); }
}
