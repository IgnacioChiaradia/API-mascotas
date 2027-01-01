package com.mascotas.api.service;

import com.mascotas.api.exception.CorreoDuplicadoException;
import com.mascotas.api.model.dto.RegistrarUsuarioDTO;
import com.mascotas.api.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    @InjectMocks
    private UsuarioService service;

    @Test
    @DisplayName("el usaurio no se guarda por que el correo existe")
    void usuario_no_se_guarda_por_correo_existe() {
        // arrange
        RegistrarUsuarioDTO request = new RegistrarUsuarioDTO("algun nombre", " AlgunCorreo@algundominio.com ", "123456");
        when(repository.existsByCorreoElectronico("alguncorreo@algundominio.com"))
                .thenReturn(true);

        // act - assert
        assertThatThrownBy(() -> service.registrarUsuario(request))
                .isInstanceOf(CorreoDuplicadoException.class);

        verify(repository, never()).save(any());
    }

}