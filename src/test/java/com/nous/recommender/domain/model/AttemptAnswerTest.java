package com.nous.recommender.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class AttemptAnswerTest {

    @Test
    void creaUnaRespuestaValida() {
        var respuesta = new AttemptAnswer(1, 4);

        assertThat(respuesta.questionId()).isEqualTo(1);
        assertThat(respuesta.optionId()).isEqualTo(4);
    }

    @Test
    void rechazaIdsQueNoSonPositivos() {
        assertThatThrownBy(() -> new AttemptAnswer(0, 4)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new AttemptAnswer(1, -1)).isInstanceOf(IllegalArgumentException.class);
    }
}
