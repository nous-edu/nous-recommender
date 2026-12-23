package com.nous.recommender.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class QuestionTest {

    private static List<AnswerOption> cincoOpciones() {
        return List.of(
            new AnswerOption(1, "No me gusta nada", 0),
            new AnswerOption(2, "Me gusta poco", 1),
            new AnswerOption(3, "Me es indiferente", 2),
            new AnswerOption(4, "Me gusta", 3),
            new AnswerOption(5, "Me gusta mucho", 4));
    }

    private static Question preguntaR1() {
        return new Question(1, "R1", RiasecArea.REALISTIC, "Armar o reparar objetos con tus manos", 1, cincoOpciones());
    }

    @Test
    void creaUnaPreguntaValida() {
        var pregunta = preguntaR1();

        assertThat(pregunta.code()).isEqualTo("R1");
        assertThat(pregunta.options()).hasSize(5);
    }

    @Test
    void rechazaUnCodeQueNoCorrespondeAlArea() {
        assertThatThrownBy(() -> new Question(1, "I1", RiasecArea.REALISTIC, "Texto", 1, cincoOpciones()))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rechazaUnCodeConFormatoInvalido() {
        assertThatThrownBy(() -> new Question(1, "R", RiasecArea.REALISTIC, "Texto", 1, cincoOpciones()))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Question(1, "RX1", RiasecArea.REALISTIC, "Texto", 1, cincoOpciones()))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rechazaUnaPreguntaSinOpciones() {
        assertThatThrownBy(() -> new Question(1, "R1", RiasecArea.REALISTIC, "Texto", 1, List.of()))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rechazaOpcionesConElMismoValor() {
        var repetidas = List.of(new AnswerOption(1, "A", 2), new AnswerOption(2, "B", 2));

        assertThatThrownBy(() -> new Question(1, "R1", RiasecArea.REALISTIC, "Texto", 1, repetidas))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void guardaUnaCopiaInmutableDeLasOpciones() {
        var original = new ArrayList<>(cincoOpciones());
        var pregunta = new Question(1, "R1", RiasecArea.REALISTIC, "Texto", 1, original);

        original.clear();

        assertThat(pregunta.options()).hasSize(5);
        assertThatThrownBy(() -> pregunta.options().add(new AnswerOption(9, "Otra", 0)))
            .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void encuentraUnaOpcionPorSuId() {
        assertThat(preguntaR1().findOption(4)).hasValueSatisfying(o -> assertThat(o.value()).isEqualTo(3));
        assertThat(preguntaR1().findOption(99)).isEmpty();
    }
}
