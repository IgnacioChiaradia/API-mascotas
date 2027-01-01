package com.mascotas.api.service;

import com.mascotas.api.exception.MascotaNotFoundException;
import com.mascotas.api.model.dto.ActualizarMascotaDTO;
import com.mascotas.api.model.dto.MascotaDTO;
import com.mascotas.api.model.dto.RegistroMascotaDTO;
import com.mascotas.api.model.entity.Mascota;
import com.mascotas.api.model.entity.TipoMascota;
import com.mascotas.api.repository.MascotaRepository;
import com.mascotas.api.repository.TipoMascotaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MascotaService {

    private final MascotaRepository mascotaRepository;
    private final TipoMascotaRepository tipoMascotaRepository;

    public MascotaService(MascotaRepository mascotaRepository, TipoMascotaRepository tipoMascotaRepository) {
        this.mascotaRepository = mascotaRepository;
        this.tipoMascotaRepository = tipoMascotaRepository;
    }

    public List<MascotaDTO> listar() {
        return mascotaRepository.findAll().stream()
                .map(MascotaDTO::fromEntity)
                .toList();
    }

    public List<MascotaDTO> listar(Boolean disponible) {
        if (disponible == null) {
            return listar();
        }
        return mascotaRepository.findByDisponible(disponible).stream()
                .map(MascotaDTO::fromEntity)
                .toList();
    }

    public MascotaDTO registrarMascota(RegistroMascotaDTO registroMascotaDTO) {
        TipoMascota tipoMascota = tipoMascotaRepository.findById(registroMascotaDTO.tipoMascotaId())
                .orElseThrow(() -> new IllegalArgumentException("Tipo de mascota no válido"));

        Mascota nuevaMascota = new Mascota(null, registroMascotaDTO.nombre(), tipoMascota, registroMascotaDTO.edad(), Boolean.TRUE);

        Mascota mascotaRegistrada = mascotaRepository.save(nuevaMascota);
        return MascotaDTO.fromEntity(mascotaRegistrada);
    }

    @Transactional
    public void borrarMascota(Long id){
        Mascota mascota = mascotaRepository.findById(id)
                .orElseThrow(() -> new MascotaNotFoundException(id));
        mascotaRepository.delete(mascota);
    }

    @Transactional
    public MascotaDTO actualizarMascota(Long id, ActualizarMascotaDTO actualizarMascotaDTO){
        TipoMascota tipoMascota = tipoMascotaRepository.findById(actualizarMascotaDTO.tipoMascotaId())
                .orElseThrow(() -> new IllegalArgumentException("Tipo de mascota no válido"));

        Mascota mascota = mascotaRepository.findById(id)
                .orElseThrow(() -> new MascotaNotFoundException(id));

        // Dentro de la transacción, JPA detecta estos cambios y los guarda al terminar
        mascota.setNombre(actualizarMascotaDTO.nombre());
        mascota.setTipoMascota(tipoMascota);
        mascota.setEdad(actualizarMascotaDTO.edad());
        mascota.setDisponible(actualizarMascotaDTO.disponible());

        return MascotaDTO.fromEntity(mascota);
    }
}
