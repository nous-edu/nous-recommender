package com.nous.recommender.config;

import jakarta.validation.constraints.NotBlank;
import java.nio.charset.StandardCharsets;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "nous.security.jwt")
public record JwtProperties(@NotBlank String secret, @NotBlank String issuer) {

    static final int MIN_SECRET_BYTES = 32;

    public JwtProperties {
        if (secret != null && secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalArgumentException(
                "JWT_SECRET debe tener al menos 32 bytes (256 bits) para HS256");
        }
    }

    @Override
    public String toString() {
        return "JwtProperties[secret=***, issuer=" + issuer + "]";
    }
}
