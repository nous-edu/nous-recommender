package com.nous.recommender.application.port.out;

import com.nous.recommender.domain.model.Question;
import java.util.List;

/** Lo que el núcleo necesita del exterior para leer el banco de preguntas. */
public interface QuestionRepositoryPort {

    /** Las preguntas con sus opciones, en el orden en que se muestran al estudiante. */
    List<Question> findAllOrdered();
}
