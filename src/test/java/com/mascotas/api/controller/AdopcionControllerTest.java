package com.mascotas.api.controller;

import com.mascotas.api.exception.MascotaNoDisponibleException;
import com.mascotas.api.exception.MascotaNotFoundException;
import com.mascotas.api.exception.UsuarioNotFoundException;
import com.mascotas.api.model.dto.AdopcionDTO;
import com.mascotas.api.service.AdopcionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdopcionController.class)
class AdopcionControllerTest {

    // Los dos ids son distintos para detectar si el controlador los pasa invertidos
    private static final String JSON_ADOPCION = """
            {
                "mascotaId": 1,
                "usuarioId": 2
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdopcionService service;

    @Test
    @DisplayName("POST /api/adopciones responde 201 con Location y la adopción creada")
    void debe_registrar_adopcion_con_status_201() throws Exception {
        // arrange
        when(service.registrarAdopcion(1L, 2L))
                .thenReturn(new AdopcionDTO(20L, 1L, "Firulais", 2L, "Ana", LocalDate.of(2027, 1, 1)));

        // act - assert
        mockMvc.perform(post("/api/adopciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_ADOPCION))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/adopciones/20"))
                .andExpect(jsonPath("$.id").value(20))
                .andExpect(jsonPath("$.mascotaId").value(1))
                .andExpect(jsonPath("$.nombreMascota").value("Firulais"))
                .andExpect(jsonPath("$.usuarioId").value(2))
                .andExpect(jsonPath("$.nombreUsuario").value("Ana"))
                .andExpect(jsonPath("$.fechaAdopcion").value("2027-01-01"));
    }

    @Test
    @DisplayName("POST /api/adopciones responde 400 si faltan los ids")
    void debe_responder_400_si_faltan_los_ids() throws Exception {
        // act - assert
        mockMvc.perform(post("/api/adopciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Datos inválidos"))
                .andExpect(jsonPath("$.errores.mascotaId").exists())
                .andExpect(jsonPath("$.errores.usuarioId").exists());

        verify(service, never()).registrarAdopcion(any(), any());
    }

    @Test
    @DisplayName("POST /api/adopciones responde 404 si la mascota no existe")
    void debe_responder_404_si_la_mascota_no_existe() throws Exception {
        // arrange
        when(service.registrarAdopcion(1L, 2L)).thenThrow(new MascotaNotFoundException(1L));

        // act - assert
        mockMvc.perform(post("/api/adopciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_ADOPCION))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Mascota no encontrada"));
    }

    @Test
    @DisplayName("POST /api/adopciones responde 404 si el usuario no existe")
    void debe_responder_404_si_el_usuario_no_existe() throws Exception {
        // arrange
        when(service.registrarAdopcion(1L, 2L)).thenThrow(new UsuarioNotFoundException(2L));

        // act - assert
        mockMvc.perform(post("/api/adopciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_ADOPCION))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Usuario no encontrado"));
    }

    @Test
    @DisplayName("POST /api/adopciones responde 409 si la mascota ya no está disponible")
    void debe_responder_409_si_la_mascota_no_esta_disponible() throws Exception {
        // arrange
        when(service.registrarAdopcion(1L, 2L)).thenThrow(new MascotaNoDisponibleException());

        // act - assert
        mockMvc.perform(post("/api/adopciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_ADOPCION))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Mascota no disponible"));
    }

}
