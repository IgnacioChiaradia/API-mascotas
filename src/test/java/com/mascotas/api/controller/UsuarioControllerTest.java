package com.mascotas.api.controller;

import com.mascotas.api.exception.CorreoDuplicadoException;
import com.mascotas.api.model.dto.RegistrarUsuarioDTO;
import com.mascotas.api.model.dto.UsuarioDTO;
import com.mascotas.api.service.UsuarioService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UsuarioController.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;

    @Test
    @DisplayName("/POST /api/usuarios responde 409 si el email ya existe")
    void registrar_usuario_con_email_duplicado() throws Exception{
        // arrange
        when(usuarioService.registrarUsuario(any()))
                .thenThrow(new CorreoDuplicadoException());

        String json = """
                {
                    "nombre": "Algún nbombre",
                    "correoElectronico": "alguncorreo@algundominio.com",
                    "telefono": "123456789"
                }
                """;

        // act - assert
        mockMvc.perform(
                post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
                )
                .andExpect(status().isConflict())
                        .andExpect(jsonPath("$.title").value("El correo ya existe")

        );
    }

    @Test
    @DisplayName("GET /api/usuarios responde 200 con la lista de usuarios")
    void debe_retornar_usuarios_con_status_200() throws Exception {
        // arrange
        when(usuarioService.listar()).thenReturn(List.of(
                new UsuarioDTO(1L, "Ana", "ana@correo.com", "111"),
                new UsuarioDTO(2L, "Beto", "beto@correo.com", "222")));

        // act - assert
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Ana"))
                .andExpect(jsonPath("$[0].correoElectronico").value("ana@correo.com"))
                .andExpect(jsonPath("$[0].telefono").value("111"))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    @DisplayName("GET /api/usuarios responde 204 cuando no hay usuarios")
    void debe_responder_204_cuando_no_hay_usuarios() throws Exception {
        // arrange
        when(usuarioService.listar()).thenReturn(List.of());

        // act - assert
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("POST /api/usuarios responde 201 con Location y el usuario creado")
    void debe_registrar_usuario_con_status_201() throws Exception {
        // arrange
        when(usuarioService.registrarUsuario(new RegistrarUsuarioDTO("Ana", "ana@correo.com", "111")))
                .thenReturn(new UsuarioDTO(7L, "Ana", "ana@correo.com", "111"));

        String json = """
                {
                    "nombre": "Ana",
                    "correoElectronico": "ana@correo.com",
                    "telefono": "111"
                }
                """;

        // act - assert
        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/usuarios/7"))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.nombre").value("Ana"))
                .andExpect(jsonPath("$.correoElectronico").value("ana@correo.com"));
    }

    @Test
    @DisplayName("POST /api/usuarios responde 400 con el detalle de los campos inválidos")
    void debe_responder_400_al_registrar_usuario_invalido() throws Exception {
        // arrange
        String json = """
                {
                    "nombre": " ",
                    "correoElectronico": "esto-no-es-un-correo"
                }
                """;

        // act - assert
        mockMvc.perform(post("/api/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Datos inválidos"))
                .andExpect(jsonPath("$.errores.length()").value(3))
                .andExpect(jsonPath("$.errores.nombre").exists())
                .andExpect(jsonPath("$.errores.correoElectronico").exists())
                .andExpect(jsonPath("$.errores.telefono").exists());

        verify(usuarioService, never()).registrarUsuario(any());
    }

}
