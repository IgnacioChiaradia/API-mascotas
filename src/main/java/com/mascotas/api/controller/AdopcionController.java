package com.mascotas.api.controller;

import com.mascotas.api.model.dto.AdopcionDTO;
import com.mascotas.api.model.dto.RegistrarAdopcionDTO;
import com.mascotas.api.service.AdopcionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/adopciones")
public class AdopcionController {

    private final AdopcionService adopcionService;

    public AdopcionController(AdopcionService adopcionService) {
        this.adopcionService = adopcionService;
    }

    @PostMapping
    public ResponseEntity<AdopcionDTO> registrar(@Valid @RequestBody RegistrarAdopcionDTO request) {
        AdopcionDTO adopcion = adopcionService.registrarAdopcion(request.mascotaId(), request.usuarioId());

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(adopcion.id())
                .toUri();

        return ResponseEntity.created(location).body(adopcion);
    }
}