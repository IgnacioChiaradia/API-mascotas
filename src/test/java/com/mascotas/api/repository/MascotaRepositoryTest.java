package com.mascotas.api.repository;

import com.mascotas.api.model.entity.Mascota;
import com.mascotas.api.model.entity.TipoMascota;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class MascotaRepositoryTest {

    @Autowired
    private MascotaRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("una mascota disponible solo se puede adoptar una vez")
    void una_mascota_solo_se_adopta_una_vez() {
        // arrange
        Long id = guardar("Firulais", true).getId();

        // act
        int primera = repository.adoptarSiEstaDisponible(id);
        int segunda = repository.adoptarSiEstaDisponible(id);

        // assert
        assertThat(primera).isEqualTo(1);
        assertThat(segunda).isZero();

        entityManager.clear();
        assertThat(repository.findById(id).orElseThrow().getDisponible()).isFalse();
    }

    @Test
    @DisplayName("el filtro devuelve solo las mascotas con esa disponibilidad")
    void filtra_por_disponibilidad() {
        // arrange
        Mascota disponible = guardar("Firulais", true);
        Mascota adoptada = guardar("Toby", false);

        // act - assert
        assertThat(repository.findByDisponible(true))
                .contains(disponible)
                .allMatch(Mascota::getDisponible);
        assertThat(repository.findByDisponible(false))
                .contains(adoptada)
                .noneMatch(Mascota::getDisponible);
    }

    private Mascota guardar(String nombre, boolean disponible) {
        TipoMascota tipo = entityManager.persist(new TipoMascota(null, "TIPO_" + nombre));
        return entityManager.persistAndFlush(new Mascota(null, nombre, tipo, 3, disponible));
    }

}
