package com.mascotas.api.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SeleccionDeRepositoriosTest {

    @Autowired
    private MascotaRepository mascotas;

    @Autowired
    private TipoMascotaRepository tipos;

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private AdopcionRepository adopciones;

    @Autowired
    @Qualifier("inMemoryMascotaRepository")
    private MascotaRepository mascotasEnMemoria;

    @Test
    @DisplayName("por defecto se inyectan los repositorios JPA")
    void por_defecto_se_inyectan_los_repositorios_jpa() {
        assertThat(mascotas).isInstanceOf(JpaMascotaRepository.class);
        assertThat(tipos).isInstanceOf(JpaTipoMascotaRepository.class);
        assertThat(usuarios).isInstanceOf(JpaUsuarioRepository.class);
        assertThat(adopciones).isInstanceOf(JpaAdopcionRepository.class);
    }

    @Test
    @DisplayName("el repositorio en memoria se obtiene por su nombre de bean")
    void el_repositorio_en_memoria_se_obtiene_por_nombre() {
        assertThat(mascotasEnMemoria).isInstanceOf(InMemoryMascotaRepository.class);
    }

}
