package com.mascotas.api.controller;

import com.mascotas.api.exception.CorreoDuplicadoException;
import com.mascotas.api.service.UsuarioService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

}