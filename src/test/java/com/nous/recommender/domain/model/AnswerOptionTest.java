package com.nous.recommender.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AnswerOptionTest {

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 4})
    void aceptaValoresDeCeroACuatro(int valor) {
        assertThat(new AnswerOption(1, "Me gusta", valor).value()).isEqualTo(valor);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 5, 100})
    void rechazaValoresFueraDelRango(int valor) {
        assertThatThrownBy(() -> new AnswerOption(1, "Me gusta", valor))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void rechazaUnTextoVacio(String texto) {
        assertThatThrownBy(() -> new AnswerOption(1, texto, 2))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
