package com.nous.recommender.domain.model;

/** Una opción de respuesta de una pregunta. El valor (0 a 4) son los puntos que suma al área. */
public record AnswerOption(int id, String text, int value) {

    public static final int MIN_VALUE = 0;
    public static final int MAX_VALUE = 4;

    public AnswerOption {
        if (id <= 0) {
            throw new IllegalArgumentException("El id de la opción debe ser positivo");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("El texto de la opción es obligatorio");
        }
        if (value < MIN_VALUE || value > MAX_VALUE) {
            throw new IllegalArgumentException("El valor de la opción debe estar entre 0 y 4");
        }
    }
}
