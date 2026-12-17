package com.nous.recommender.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class JwtPropertiesTest {

    private static final String SECRETO_VALIDO = "a".repeat(32);

    @Test
    void aceptaUnSecretoDe32BytesOMas() {
        var props = new JwtProperties(SECRETO_VALIDO, "nous-api-core");

        assertThat(props.issuer()).isEqualTo("nous-api-core");
    }

    @Test
    void rechazaUnSecretoCorto() {
        assertThatThrownBy(() -> new JwtProperties("a".repeat(31), "nous-api-core"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("32 bytes");
    }

    @Test
    void noMuestraElSecretoEnToString() {
        var props = new JwtProperties(SECRETO_VALIDO, "nous-api-core");

        assertThat(props.toString()).doesNotContain(SECRETO_VALIDO);
    }
}
