package com.mascotas.api.service;

import com.mascotas.api.exception.MascotaNoDisponibleException;
import com.mascotas.api.exception.MascotaNotFoundException;
import com.mascotas.api.exception.UsuarioNotFoundException;
import com.mascotas.api.model.TipoMascotaEnum;
import com.mascotas.api.model.dto.AdopcionDTO;
import com.mascotas.api.model.entity.Adopcion;
import com.mascotas.api.model.entity.Mascota;
import com.mascotas.api.model.entity.TipoMascota;
import com.mascotas.api.model.entity.Usuario;
import com.mascotas.api.repository.AdopcionRepository;
import com.mascotas.api.repository.MascotaRepository;
import com.mascotas.api.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdopcionServiceTest {

    private static final LocalDate FECHA = LocalDate.of(2027, 1, 1);

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private AdopcionRepository adopcionRepository;

    @InjectMocks
    private AdopcionService service;

    private final Mascota mascota = new Mascota(1L, "Firulais",
            new TipoMascota(2L, TipoMascotaEnum.PERRO.name()), 3, true);

    private final Usuario usuario = new Usuario(2L, "Ana", "ana@correo.com", "111");

    @Test
    @DisplayName("registra la adopción cuando la mascota está disponible")
    void registra_adopcion_si_la_mascota_esta_disponible() {
        // arrange
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuario));
        when(mascotaRepository.adoptarSiEstaDisponible(1L)).thenReturn(true);
        when(adopcionRepository.save(any())).thenReturn(new Adopcion(20L, mascota, usuario, FECHA));

        // act
        AdopcionDTO resultado = service.registrarAdopcion(1L, 2L);

        // assert
        assertThat(resultado).isEqualTo(new AdopcionDTO(20L, 1L, "Firulais", 2L, "Ana", FECHA));

        ArgumentCaptor<Adopcion> captor = ArgumentCaptor.forClass(Adopcion.class);
        verify(adopcionRepository).save(captor.capture());
        Adopcion enviada = captor.getValue();
        assertThat(enviada.getId()).isNull();
        assertThat(enviada.getMascota()).isSameAs(mascota);
        assertThat(enviada.getUsuario()).isSameAs(usuario);
        assertThat(enviada.getFechaAdopcion()).isNotNull();
    }

    @Test
    @DisplayName("no registra la adopción si la mascota no existe")
    void no_registra_adopcion_si_la_mascota_no_existe() {
        // arrange
        when(mascotaRepository.findById(1L)).thenReturn(Optional.empty());

        // act - assert
        assertThatThrownBy(() -> service.registrarAdopcion(1L, 2L))
                .isInstanceOf(MascotaNotFoundException.class);

        verify(mascotaRepository, never()).adoptarSiEstaDisponible(any());
        verify(adopcionRepository, never()).save(any());
    }

    @Test
    @DisplayName("si el usuario no existe, la mascota no se marca como adoptada")
    void no_adopta_la_mascota_si_el_usuario_no_existe() {
        // arrange
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.empty());

        // act - assert
        assertThatThrownBy(() -> service.registrarAdopcion(1L, 2L))
                .isInstanceOf(UsuarioNotFoundException.class);

        verify(mascotaRepository, never()).adoptarSiEstaDisponible(any());
        verify(adopcionRepository, never()).save(any());
    }

    @Test
    @DisplayName("no registra la adopción si la mascota ya no está disponible")
    void no_registra_adopcion_si_la_mascota_no_esta_disponible() {
        // arrange
        when(mascotaRepository.findById(1L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuario));
        when(mascotaRepository.adoptarSiEstaDisponible(1L)).thenReturn(false);

        // act - assert
        assertThatThrownBy(() -> service.registrarAdopcion(1L, 2L))
                .isInstanceOf(MascotaNoDisponibleException.class);

        verify(adopcionRepository, never()).save(any());
    }

}
