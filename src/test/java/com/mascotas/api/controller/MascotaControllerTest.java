package com.mascotas.api.controller;


import com.mascotas.api.model.TipoMascotaEnum;
import com.mascotas.api.model.dto.MascotaDTO;
import com.mascotas.api.model.entity.TipoMascota;
import com.mascotas.api.service.MascotaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MascotaController.class)
class MascotaControllerTest {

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

}