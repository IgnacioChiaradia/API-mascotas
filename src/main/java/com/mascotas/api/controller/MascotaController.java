package com.mascotas.api.controller;

import com.mascotas.api.model.MascotaDTO;
import com.mascotas.api.service.MascotaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/mascotas")
public class MascotaController {

    private final MascotaService service;

    public MascotaController(MascotaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<MascotaDTO>> listar(@RequestParam(required = false) Boolean disponible){

        List<MascotaDTO> mascotas = service.listar(disponible);

        if (mascotas.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(mascotas);
    }


}
