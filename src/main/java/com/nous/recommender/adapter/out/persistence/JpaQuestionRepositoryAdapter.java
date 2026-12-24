package com.nous.recommender.adapter.out.persistence;

import com.nous.recommender.adapter.out.persistence.entity.QuestionEntity;
import com.nous.recommender.application.port.out.QuestionRepositoryPort;
import com.nous.recommender.domain.model.AnswerOption;
import com.nous.recommender.domain.model.Question;
import com.nous.recommender.domain.model.RiasecArea;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

/** Adaptador de salida: implementa el puerto con PostgreSQL y convierte las entidades JPA al modelo del dominio. */
public class JpaQuestionRepositoryAdapter implements QuestionRepositoryPort {

    private final SpringDataQuestionRepository repository;

    public JpaQuestionRepositoryAdapter(SpringDataQuestionRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Question> findAllOrdered() {
        return repository.findAllByOrderByPositionAsc().stream()
            .map(JpaQuestionRepositoryAdapter::toDomain)
            .toList();
    }

    private static Question toDomain(QuestionEntity entity) {
        RiasecArea area = RiasecArea.fromLetter(entity.getArea())
            .orElseThrow(() -> new IllegalStateException(
                "Área desconocida en la base de datos para la pregunta " + entity.getCode()));
        List<AnswerOption> options = entity.getOptions().stream()
            .map(o -> new AnswerOption(o.getId(), o.getText(), o.getPoints()))
            .toList();
        return new Question(entity.getId(), entity.getCode(), area, entity.getText(),
            entity.getPosition(), options);
    }
}
