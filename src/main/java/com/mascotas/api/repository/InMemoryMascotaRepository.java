package com.mascotas.api.repository;

import com.mascotas.api.model.entity.Mascota;
import com.mascotas.api.model.entity.TipoMascota;
import com.mascotas.api.model.TipoMascotaEnum;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryMascotaRepository implements MascotaRepository{

    //utilizo concurrentHashMap por si llegara a pasar el caso en el que dos personas quieren adoptar a una misma mascota al mismo tiempo
    private final Map<Long, Mascota> mascotas = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong(3L);

    public InMemoryMascotaRepository() {
        mascotas.put(1L, new Mascota(1L, "Luna", new TipoMascota(1L, TipoMascotaEnum.PERRO.name()), 2, true));
        mascotas.put(2L, new Mascota(2L, "Michi", new TipoMascota(2L, TipoMascotaEnum.GATO.name()), 1, false));
        mascotas.put(3L, new Mascota(3L, "Rocky", new TipoMascota(3L, TipoMascotaEnum.PERRO.name()), 4, true));
    }

    @Override
    public List<Mascota> findAll() { return List.copyOf(mascotas.values()); }

    public List<Mascota> findByDisponible(Boolean disponible) {
        return mascotas.values().stream()
                .filter(m -> disponible.equals(m.getDisponible()))
                .toList();
    }

    @Override
    public Mascota save(Mascota mascota) {
        if(mascota.getId() == null){
            mascota.setId(secuencia.incrementAndGet());
        }
        mascotas.put(mascota.getId(), mascota);
        return mascota;
    }

    @Override
    public Optional<Mascota> findById(Long id) {
        return Optional.ofNullable(mascotas.get(id));
    }

    @Override
    public boolean existsById(Long id) {
        return false;
    }

    @Override
    public Optional<Mascota> update(Long id, String nombre, TipoMascota tipoMascota, Integer edad, Boolean disponible) {
        Mascota actualizada = mascotas.computeIfPresent(id, (key, mascotas) -> {
            mascotas.setNombre(nombre);
            mascotas.setTipoMascota(tipoMascota);
            mascotas.setEdad(edad);
            mascotas.setDisponible(disponible);
            return mascotas;
        });
        return Optional.ofNullable(actualizada);
    }

    @Override
    public boolean deleteById(Long id) {
        return mascotas.remove(id) != null;
    }

    @Override
    public boolean adoptarSiEstaDisponible(Long mascotaId) {
        AtomicBoolean adoptada = new AtomicBoolean(false);

        mascotas.computeIfPresent(mascotaId, (key, mascota) -> {
           if(Boolean.TRUE.equals(mascota.getDisponible())){
               mascota.setDisponible(false);
               adoptada.set(true);
           }
           return mascota;
        });

        return adoptada.get();
    }
}
