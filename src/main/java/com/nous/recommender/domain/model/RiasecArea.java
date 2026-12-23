package com.nous.recommender.domain.model;

import java.util.Arrays;
import java.util.Optional;

/**
 * Las seis áreas del modelo RIASEC (ADR-006).
 * El orden de declaración es el orden de desempate: R, I, A, S, E, C.
 */
public enum RiasecArea {
    REALISTIC('R'),
    INVESTIGATIVE('I'),
    ARTISTIC('A'),
    SOCIAL('S'),
    ENTERPRISING('E'),
    CONVENTIONAL('C');

    private final char letter;

    RiasecArea(char letter) {
        this.letter = letter;
    }

    public char letter() {
        return letter;
    }

    public static Optional<RiasecArea> fromLetter(char letter) {
        char mayuscula = Character.toUpperCase(letter);
        return Arrays.stream(values()).filter(area -> area.letter == mayuscula).findFirst();
    }
}
