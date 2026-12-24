package com.nous.recommender.domain.model;

/** Lo que el estudiante eligió en una pregunta: la pregunta y la opción. */
public record AttemptAnswer(int questionId, int optionId) {

    public AttemptAnswer {
        if (questionId <= 0 || optionId <= 0) {
            throw new IllegalArgumentException("La pregunta y la opción deben tener un id positivo");
        }
    }
}
