package com.nous.recommender.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.nous.recommender.IntegrationTestBase;
import com.nous.recommender.application.port.out.QuestionRepositoryPort;
import com.nous.recommender.domain.model.AnswerOption;
import com.nous.recommender.domain.model.Question;
import com.nous.recommender.domain.model.RiasecArea;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class JpaQuestionRepositoryAdapterTest extends IntegrationTestBase {

    @Autowired
    private QuestionRepositoryPort questions;

    @Test
    void devuelveLas36PreguntasDelAdr() {
        assertThat(questions.findAllOrdered()).hasSize(36);
    }

    @Test
    void hay6PreguntasPorArea() {
        Map<RiasecArea, Long> porArea = questions.findAllOrdered().stream()
            .collect(Collectors.groupingBy(Question::area, Collectors.counting()));

        assertThat(porArea).hasSize(6).allSatisfy((area, cantidad) -> assertThat(cantidad).isEqualTo(6L));
    }

    @Test
    void estanEnElOrdenIntercaladoDelAdr() {
        List<Question> todas = questions.findAllOrdered();

        assertThat(todas).extracting(Question::code)
            .startsWith("R1", "I1", "A1", "S1", "E1", "C1", "R2", "I2", "A2", "S2", "E2", "C2")
            .endsWith("C6");
        assertThat(todas).extracting(Question::position)
            .containsExactlyElementsOf(IntStream.rangeClosed(1, 36).boxed().toList());
    }

    @Test
    void cadaPreguntaTieneCincoOpcionesDeCeroACuatro() {
        assertThat(questions.findAllOrdered()).allSatisfy(pregunta -> {
            assertThat(pregunta.options()).extracting(AnswerOption::value).containsExactly(0, 1, 2, 3, 4);
            assertThat(pregunta.options()).extracting(AnswerOption::text).containsExactly(
                "No me gusta nada", "Me gusta poco", "Me es indiferente", "Me gusta", "Me gusta mucho");
        });
    }

    @Test
    void losIdentificadoresNoSeRepiten() {
        List<Question> todas = questions.findAllOrdered();

        assertThat(todas).extracting(Question::id).doesNotHaveDuplicates();
        assertThat(todas).flatExtracting(Question::options).extracting(AnswerOption::id)
            .hasSize(180).doesNotHaveDuplicates();
    }

    @Test
    void laPrimeraPreguntaEsR1ConElTextoDelAdr() {
        Question primera = questions.findAllOrdered().get(0);

        assertThat(primera.code()).isEqualTo("R1");
        assertThat(primera.area()).isEqualTo(RiasecArea.REALISTIC);
        assertThat(primera.text()).isEqualTo("Armar o reparar objetos, aparatos o muebles con tus propias manos");
    }
}
