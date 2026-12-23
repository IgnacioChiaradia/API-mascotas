package com.mascotas.api.repository;

import com.mascotas.api.model.entity.TipoMascota;
import com.mascotas.api.model.TipoMascotaEnum;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryTipoMascotaRepository implements TipoMascotaRepository{
    private final Map<Long, TipoMascota> tipos = new ConcurrentHashMap<>();

    public InMemoryTipoMascotaRepository() {
        tipos.put(1L, new TipoMascota(1L, TipoMascotaEnum.PERRO.name()));
        tipos.put(2L, new TipoMascota(2L, TipoMascotaEnum.GATO.name()));
    }

    public Optional<TipoMascota> findById(Long id) {
        return Optional.ofNullable(tipos.get(id));
    }
}
