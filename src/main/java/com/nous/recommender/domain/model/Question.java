package com.nous.recommender.domain.model;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/** Una pregunta del test. Mide una sola área y su `code` (R1, I3...) es el identificador estable. */
public record Question(int id, String code, RiasecArea area, String text, int position,
                       List<AnswerOption> options) {

    private static final Pattern CODE_FORMAT = Pattern.compile("^[RIASEC][0-9]+$");

    public Question {
        Objects.requireNonNull(area, "El área es obligatoria");
        Objects.requireNonNull(options, "Las opciones son obligatorias");
        if (id <= 0) {
            throw new IllegalArgumentException("El id de la pregunta debe ser positivo");
        }
        if (code == null || !CODE_FORMAT.matcher(code).matches() || code.charAt(0) != area.letter()) {
            throw new IllegalArgumentException("El code debe empezar con la letra del área, por ejemplo R1");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("El texto de la pregunta es obligatorio");
        }
        if (position < 1) {
            throw new IllegalArgumentException("La posición debe ser 1 o mayor");
        }
        options = List.copyOf(options);
        if (options.isEmpty()) {
            throw new IllegalArgumentException("La pregunta necesita al menos una opción");
        }
        long valoresDistintos = options.stream().mapToInt(AnswerOption::value).distinct().count();
        if (valoresDistintos != options.size()) {
            throw new IllegalArgumentException("Las opciones de una pregunta no pueden repetir su valor");
        }
    }

    public Optional<AnswerOption> findOption(int optionId) {
        return options.stream().filter(opcion -> opcion.id() == optionId).findFirst();
    }
}
