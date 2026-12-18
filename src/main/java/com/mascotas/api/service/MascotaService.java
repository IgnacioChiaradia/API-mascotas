package com.mascotas.api.service;

import com.mascotas.api.exception.MascotaNotFoundException;
import com.mascotas.api.model.Mascota;
import com.mascotas.api.model.MascotaDTO;
import com.mascotas.api.model.RegistroMascotaDTO;
import com.mascotas.api.repository.MascotaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MascotaService {

    private final MascotaRepository repository;

    public MascotaService(MascotaRepository repository) {this.repository = repository; }

    public List<MascotaDTO> listar() {
        return repository.findAll().stream()
                .map(MascotaDTO::fromEntity)
                .toList();
    }

    public List<MascotaDTO> listar(Boolean disponible) {
        if (disponible == null) {
            return listar();
        }
        return repository.findByDisponible(disponible).stream()
                .map(MascotaDTO::fromEntity)
                .toList();
    }

    public MascotaDTO registrarMascota(RegistroMascotaDTO mascotaDTO) {
        Mascota nuevaMascota = new Mascota(null, mascotaDTO.nombre(), mascotaDTO.tipoMascota(), mascotaDTO.edad(), Boolean.TRUE);

        Mascota mascotaRegistrada = repository.save(nuevaMascota);
        return MascotaDTO.fromEntity(mascotaRegistrada);
    }

    public void borrarMascota(Long id){
        boolean eliminada = repository.deleteById(id);
        if(!eliminada){
            throw new MascotaNotFoundException(id);
        }
    }
}
