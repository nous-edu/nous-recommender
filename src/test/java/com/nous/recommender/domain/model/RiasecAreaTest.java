package com.nous.recommender.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class RiasecAreaTest {

    @Test
    void elOrdenDeDeclaracionEsElDeDesempate() {
        var letras = Arrays.stream(RiasecArea.values()).map(a -> String.valueOf(a.letter())).toList();

        assertThat(String.join("", letras)).isEqualTo("RIASEC");
    }

    @Test
    void encuentraElAreaPorSuLetraSinImportarLaMayuscula() {
        assertThat(RiasecArea.fromLetter('I')).contains(RiasecArea.INVESTIGATIVE);
        assertThat(RiasecArea.fromLetter('s')).contains(RiasecArea.SOCIAL);
    }

    @Test
    void unaLetraDesconocidaNoEncuentraArea() {
        assertThat(RiasecArea.fromLetter('X')).isEmpty();
    }
}
