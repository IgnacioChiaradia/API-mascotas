package com.mascotas.api.service;

import com.mascotas.api.exception.MascotaNotFoundException;
import com.mascotas.api.model.TipoMascotaEnum;
import com.mascotas.api.model.dto.ActualizarMascotaDTO;
import com.mascotas.api.model.dto.MascotaDTO;
import com.mascotas.api.model.dto.RegistroMascotaDTO;
import com.mascotas.api.model.entity.Mascota;
import com.mascotas.api.model.entity.TipoMascota;
import com.mascotas.api.repository.MascotaRepository;
import com.mascotas.api.repository.TipoMascotaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MascotaServiceTest {

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private TipoMascotaRepository tipoMascotaRepository;

    @InjectMocks
    private MascotaService service;

    private final TipoMascota perro = new TipoMascota(2L, TipoMascotaEnum.PERRO.name());

    @Test
    @DisplayName("sin filtro lista todas las mascotas")
    void lista_todas_las_mascotas_si_no_hay_filtro() {
        // arrange
        when(mascotaRepository.findAll()).thenReturn(List.of(
                new Mascota(1L, "Firulais", perro, 3, true),
                new Mascota(2L, "Rocky", perro, 5, false)));

        // act
        List<MascotaDTO> resultado = service.listar(null);

        // assert
        assertThat(resultado).containsExactly(
                new MascotaDTO(1L, "Firulais", perro, 3, true),
                new MascotaDTO(2L, "Rocky", perro, 5, false));
        verify(mascotaRepository, never()).findByDisponible(any());
    }

    @ParameterizedTest(name = "disponible = {0}")
    @ValueSource(booleans = {true, false})
    @DisplayName("con filtro busca por disponibilidad")
    void filtra_las_mascotas_por_disponibilidad(boolean disponible) {
        // arrange
        when(mascotaRepository.findByDisponible(disponible))
                .thenReturn(List.of(new Mascota(1L, "Firulais", perro, 3, disponible)));

        // act
        List<MascotaDTO> resultado = service.listar(disponible);

        // assert
        assertThat(resultado).containsExactly(new MascotaDTO(1L, "Firulais", perro, 3, disponible));
        verify(mascotaRepository, never()).findAll();
    }

    @Test
    @DisplayName("una mascota nueva se guarda como disponible")
    void registra_la_mascota_como_disponible() {
        // arrange
        when(tipoMascotaRepository.findById(2L)).thenReturn(Optional.of(perro));
        when(mascotaRepository.save(any())).thenReturn(new Mascota(10L, "Firulais", perro, 3, true));

        // act
        MascotaDTO resultado = service.registrarMascota(new RegistroMascotaDTO("Firulais", 2L, 3));

        // assert
        assertThat(resultado).isEqualTo(new MascotaDTO(10L, "Firulais", perro, 3, true));

        ArgumentCaptor<Mascota> captor = ArgumentCaptor.forClass(Mascota.class);
        verify(mascotaRepository).save(captor.capture());
        Mascota enviada = captor.getValue();
        assertThat(enviada.getId()).isNull();
        assertThat(enviada.getNombre()).isEqualTo("Firulais");
        assertThat(enviada.getTipoMascota()).isSameAs(perro);
        assertThat(enviada.getEdad()).isEqualTo(3);
        assertThat(enviada.getDisponible()).isTrue();
    }

    @Test
    @DisplayName("no registra la mascota si el tipo no existe")
    void no_registra_la_mascota_si_el_tipo_no_existe() {
        // arrange
        when(tipoMascotaRepository.findById(99L)).thenReturn(Optional.empty());

        // act - assert
        assertThatThrownBy(() -> service.registrarMascota(new RegistroMascotaDTO("Firulais", 99L, 3)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Tipo de mascota no válido");

        verifyNoInteractions(mascotaRepository);
    }

    @Test
    @DisplayName("actualiza la mascota con los datos recibidos")
    void actualiza_la_mascota() {
        // arrange
        when(tipoMascotaRepository.findById(2L)).thenReturn(Optional.of(perro));
        TipoMascota gato = new TipoMascota(1L, TipoMascotaEnum.GATO.name());
        Mascota mascota = new Mascota(5L, "Michi", gato, 1, true);
        when(mascotaRepository.findById(5L)).thenReturn(Optional.of(mascota));

        // act
        MascotaDTO resultado = service.actualizarMascota(5L, new ActualizarMascotaDTO("Rocky", 2L, 4, false));

        // assert
        MascotaDTO esperada = new MascotaDTO(5L, "Rocky", perro, 4, false);
        assertThat(resultado).isEqualTo(esperada);
        assertThat(MascotaDTO.fromEntity(mascota)).isEqualTo(esperada);
    }

    @Test
    @DisplayName("no actualiza la mascota si el tipo no existe")
    void no_actualiza_la_mascota_si_el_tipo_no_existe() {
        // arrange
        when(tipoMascotaRepository.findById(99L)).thenReturn(Optional.empty());

        // act - assert
        assertThatThrownBy(() -> service.actualizarMascota(5L, new ActualizarMascotaDTO("Rocky", 99L, 4, false)))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(mascotaRepository);
    }

    @Test
    @DisplayName("falla al actualizar una mascota que no existe")
    void falla_al_actualizar_una_mascota_inexistente() {
        // arrange
        when(tipoMascotaRepository.findById(2L)).thenReturn(Optional.of(perro));
        when(mascotaRepository.findById(99L)).thenReturn(Optional.empty());

        // act - assert
        assertThatThrownBy(() -> service.actualizarMascota(99L, new ActualizarMascotaDTO("Rocky", 2L, 4, false)))
                .isInstanceOf(MascotaNotFoundException.class);
    }

    @Test
    @DisplayName("borra una mascota existente")
    void borra_una_mascota_existente() {
        // arrange
        Mascota mascota = new Mascota(5L, "Rocky", perro, 4, true);
        when(mascotaRepository.findById(5L)).thenReturn(Optional.of(mascota));

        // act
        service.borrarMascota(5L);

        // assert
        verify(mascotaRepository).delete(mascota);
    }

    @Test
    @DisplayName("falla al borrar una mascota que no existe")
    void falla_al_borrar_una_mascota_inexistente() {
        // arrange
        when(mascotaRepository.findById(99L)).thenReturn(Optional.empty());

        // act - assert
        assertThatThrownBy(() -> service.borrarMascota(99L))
                .isInstanceOf(MascotaNotFoundException.class);

        verify(mascotaRepository, never()).delete(any());
    }

}
