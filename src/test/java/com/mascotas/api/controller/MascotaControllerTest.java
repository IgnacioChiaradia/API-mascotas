package com.mascotas.api.controller;


import com.mascotas.api.exception.MascotaNotFoundException;
import com.mascotas.api.model.TipoMascotaEnum;
import com.mascotas.api.model.dto.ActualizarMascotaDTO;
import com.mascotas.api.model.dto.MascotaDTO;
import com.mascotas.api.model.dto.RegistroMascotaDTO;
import com.mascotas.api.model.entity.TipoMascota;
import com.mascotas.api.service.MascotaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MascotaController.class)
class MascotaControllerTest {

    private static final String JSON_ACTUALIZAR = """
            {
                "nombre": "Michi",
                "tipoMascotaId": 1,
                "edad": 4,
                "disponible": false
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MascotaService service;

    @Test
    @DisplayName("GET /api/mascotas retorna lista de mascotas y un statis 200")
    void debe_retornar_mascotas_con_status_200() throws Exception{
        // arrange
        TipoMascota perro = new TipoMascota(1L, TipoMascotaEnum.PERRO.name());
        TipoMascota gato = new TipoMascota(2L, TipoMascotaEnum.GATO.name());

        MascotaDTO perro_0 = new MascotaDTO(1L, "perro_0", perro, 1, true);
        MascotaDTO gato_1 = new MascotaDTO(2L, "gato_1", gato, 1, false);

        List<MascotaDTO> mascotas = List.of(perro_0, gato_1);

        when(service.listar(null)).thenReturn(mascotas);

        // act - assert
        mockMvc.perform(get("/api/mascotas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre").value("perro_0"))
                .andExpect(jsonPath("$[0].tipoMascota.nombre").value("PERRO"))
                .andExpect(jsonPath("$[0].edad").value(1))
                .andExpect(jsonPath("$[0].disponible").value(true))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].nombre").value("gato_1"))
                .andExpect(jsonPath("$[1].tipoMascota.nombre").value("GATO"))
                .andExpect(jsonPath("$[1].edad").value(1))
                .andExpect(jsonPath("$[1].disponible").value(false));
    }

    @Test
    @DisplayName("GET /api/mascotas responde 204 cuando no hay mascotas")
    void debe_responder_204_cuando_no_hay_mascotas() throws Exception{
        // arrange
        when(service.listar(null)).thenReturn(List.of());

        // act - assert
        mockMvc.perform(get("/api/mascotas"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /api/mascotas?disponible=true pasa el filtro al servicio y responde 200")
    void debe_filtrar_mascotas_por_disponible() throws Exception {
        // arrange
        TipoMascota perro = new TipoMascota(1L, TipoMascotaEnum.PERRO.name());
        when(service.listar(true)).thenReturn(List.of(new MascotaDTO(1L, "Firulais", perro, 3, true)));

        // act - assert
        mockMvc.perform(get("/api/mascotas").param("disponible", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Firulais"))
                .andExpect(jsonPath("$[0].disponible").value(true));
    }

    @Test
    @DisplayName("POST /api/mascotas responde 201 con Location y la mascota creada")
    void debe_registrar_mascota_con_status_201() throws Exception {
        // arrange
        TipoMascota perro = new TipoMascota(2L, TipoMascotaEnum.PERRO.name());
        when(service.registrarMascota(new RegistroMascotaDTO("Firulais", 2L, 3)))
                .thenReturn(new MascotaDTO(10L, "Firulais", perro, 3, true));

        String json = """
                {
                    "nombre": "Firulais",
                    "tipoMascotaId": 2,
                    "edad": 3
                }
                """;

        // act - assert
        mockMvc.perform(post("/api/mascotas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/mascotas/10"))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.nombre").value("Firulais"))
                .andExpect(jsonPath("$.disponible").value(true));
    }

    @Test
    @DisplayName("POST /api/mascotas responde 400 con el detalle de los campos inválidos")
    void debe_responder_400_al_registrar_mascota_invalida() throws Exception {
        // arrange
        String json = """
                {
                    "nombre": " ",
                    "edad": -1
                }
                """;

        // act - assert
        mockMvc.perform(post("/api/mascotas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Datos inválidos"))
                .andExpect(jsonPath("$.errores.length()").value(3))
                .andExpect(jsonPath("$.errores.nombre").exists())
                .andExpect(jsonPath("$.errores.tipoMascotaId").exists())
                .andExpect(jsonPath("$.errores.edad").exists());

        verify(service, never()).registrarMascota(any());
    }

    @Test
    @DisplayName("POST /api/mascotas responde 400 si el tipo de mascota no existe")
    void debe_responder_400_si_el_tipo_de_mascota_no_existe() throws Exception {
        // arrange
        when(service.registrarMascota(new RegistroMascotaDTO("Firulais", 99L, 3)))
                .thenThrow(new IllegalArgumentException("Tipo de mascota no válido"));

        String json = """
                {
                    "nombre": "Firulais",
                    "tipoMascotaId": 99,
                    "edad": 3
                }
                """;

        // act - assert
        mockMvc.perform(post("/api/mascotas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Argumento inválido"))
                .andExpect(jsonPath("$.detail").value("Tipo de mascota no válido"));
    }

    @Test
    @DisplayName("PUT /api/mascotas/{id} responde 200 con la mascota actualizada")
    void debe_actualizar_mascota_con_status_200() throws Exception {
        // arrange
        TipoMascota gato = new TipoMascota(1L, TipoMascotaEnum.GATO.name());
        when(service.actualizarMascota(5L, new ActualizarMascotaDTO("Michi", 1L, 4, false)))
                .thenReturn(new MascotaDTO(5L, "Michi", gato, 4, false));

        // act - assert
        mockMvc.perform(put("/api/mascotas/{id}", 5)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_ACTUALIZAR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.nombre").value("Michi"))
                .andExpect(jsonPath("$.edad").value(4))
                .andExpect(jsonPath("$.disponible").value(false));
    }

    @Test
    @DisplayName("PUT /api/mascotas/{id} responde 400 si faltan datos obligatorios")
    void debe_responder_400_al_actualizar_con_datos_invalidos() throws Exception {
        // act - assert
        mockMvc.perform(put("/api/mascotas/{id}", 5)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Datos inválidos"))
                .andExpect(jsonPath("$.errores.length()").value(4));

        verify(service, never()).actualizarMascota(any(), any());
    }

    @Test
    @DisplayName("PUT /api/mascotas/{id} responde 404 si la mascota no existe")
    void debe_responder_404_al_actualizar_mascota_inexistente() throws Exception {
        // arrange
        when(service.actualizarMascota(99L, new ActualizarMascotaDTO("Michi", 1L, 4, false)))
                .thenThrow(new MascotaNotFoundException(99L));

        // act - assert
        mockMvc.perform(put("/api/mascotas/{id}", 99)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_ACTUALIZAR))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Mascota no encontrada"));
    }

    @Test
    @DisplayName("DELETE /api/mascotas/{id} responde 204 y borra la mascota indicada")
    void debe_borrar_mascota_con_status_204() throws Exception {
        // act - assert
        mockMvc.perform(delete("/api/mascotas/{id}", 5))
                .andExpect(status().isNoContent());

        verify(service).borrarMascota(5L);
    }

    @Test
    @DisplayName("DELETE /api/mascotas/{id} responde 409 si la mascota tiene adopciones")
    void debe_responder_409_al_borrar_mascota_con_adopciones() throws Exception {
        // arrange
        doThrow(new DataIntegrityViolationException("fk")).when(service).borrarMascota(5L);

        // act - assert
        mockMvc.perform(delete("/api/mascotas/{id}", 5))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflicto de datos"));
    }

    @Test
    @DisplayName("DELETE /api/mascotas/{id} responde 404 si la mascota no existe")
    void debe_responder_404_al_borrar_mascota_inexistente() throws Exception {
        // arrange
        doThrow(new MascotaNotFoundException(99L)).when(service).borrarMascota(99L);

        // act - assert
        mockMvc.perform(delete("/api/mascotas/{id}", 99))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Mascota no encontrada"));
    }

}
