package com.nous.recommender.domain.model;

import java.time.Instant;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Un test contestado por un estudiante (ADR-006). Es inmutable: una vez creado no cambia.
 * El cálculo de los puntajes lo hace ScoringPolicy; aquí solo se garantiza que el intento sea coherente.
 */
public record TestAttempt(UUID id, UUID userId, Instant createdAt,
                          Map<RiasecArea, Integer> scores,
                          List<RiasecArea> topAreas,
                          List<AttemptAnswer> answers) {

    /** 6 preguntas por área x 4 puntos como máximo cada una. */
    public static final int MAX_AREA_SCORE = 24;
    public static final int MAX_TOP_AREAS = 3;

    public TestAttempt {
        Objects.requireNonNull(id, "El id es obligatorio");
        Objects.requireNonNull(userId, "El usuario es obligatorio");
        Objects.requireNonNull(createdAt, "La fecha es obligatoria");
        Objects.requireNonNull(scores, "Los puntajes son obligatorios");
        Objects.requireNonNull(topAreas, "Las áreas principales son obligatorias");
        Objects.requireNonNull(answers, "Las respuestas son obligatorias");

        if (scores.size() != RiasecArea.values().length) {
            throw new IllegalArgumentException("Debe haber un puntaje por cada una de las seis áreas");
        }
        for (RiasecArea area : RiasecArea.values()) {
            Integer puntaje = scores.get(area);
            if (puntaje == null) {
                throw new IllegalArgumentException("Falta el puntaje del área " + area);
            }
            if (puntaje < 0 || puntaje > MAX_AREA_SCORE) {
                throw new IllegalArgumentException("El puntaje de cada área debe estar entre 0 y " + MAX_AREA_SCORE);
            }
        }

        topAreas = List.copyOf(topAreas);
        if (topAreas.size() > MAX_TOP_AREAS) {
            throw new IllegalArgumentException("Puede haber como máximo " + MAX_TOP_AREAS + " áreas principales");
        }
        if (new HashSet<>(topAreas).size() != topAreas.size()) {
            throw new IllegalArgumentException("Las áreas principales no pueden repetirse");
        }

        answers = List.copyOf(answers);
        long preguntasDistintas = answers.stream().map(AttemptAnswer::questionId).distinct().count();
        if (preguntasDistintas != answers.size()) {
            throw new IllegalArgumentException("Una pregunta no puede responderse dos veces");
        }

        scores = Collections.unmodifiableMap(new EnumMap<>(scores));
    }

    public int scoreOf(RiasecArea area) {
        return scores.get(area);
    }
}
