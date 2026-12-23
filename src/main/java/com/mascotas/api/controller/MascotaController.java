package com.mascotas.api.controller;

import com.mascotas.api.model.dto.ActualizarMascotaDTO;
import com.mascotas.api.model.dto.RegistroMascotaDTO;
import com.mascotas.api.model.dto.MascotaDTO;
import com.mascotas.api.service.MascotaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;


@RestController
@RequestMapping("/api/mascotas")
public class MascotaController {

    private final MascotaService service;

    public MascotaController(MascotaService service) { this.service = service; }

    @GetMapping
    public ResponseEntity<List<MascotaDTO>> listar(@RequestParam(required = false) Boolean disponible){
        List<MascotaDTO> mascotas = service.listar(disponible);
        if (mascotas.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(mascotas);
    }

    @PostMapping
    public ResponseEntity<MascotaDTO> registrar(@Valid @RequestBody RegistroMascotaDTO request){
        MascotaDTO creada = service.registrarMascota(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creada.id())
                .toUri();
        return ResponseEntity.created(location).body(creada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(@PathVariable Long id){
        service.borrarMascota(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<MascotaDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarMascotaDTO request) {
        return ResponseEntity.ok(service.actualizarMascota(id, request));
    }
}
