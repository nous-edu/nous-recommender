package com.nous.recommender.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

class SecurityConfigRolesTest {

    private static final String USUARIO = "11111111-1111-1111-1111-111111111111";

    private final JwtAuthenticationConverter converter =
        new SecurityConfig().jwtAuthenticationConverter();

    @ParameterizedTest
    @ValueSource(strings = {"Student", "University", "Admin"})
    void convierteCadaRolValidoEnUnaAutoridad(String rol) {
        var auth = converter.convert(jwtConRol(rol));

        assertThat(roles(auth)).containsExactly("ROLE_" + rol);
    }

    @Test
    void usaElSubComoIdentidadDelUsuario() {
        var auth = converter.convert(jwtConRol("Student"));

        assertThat(auth.getName()).isEqualTo(USUARIO);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Hacker", "student", "STUDENT", "Student Admin", ""})
    void ignoraRolesDesconocidosOMalEscritos(String rol) {
        var auth = converter.convert(jwtConRol(rol));

        assertThat(roles(auth)).isEmpty();
    }

    @Test
    void sinClaimDeRolNoTieneRoles() {
        var auth = converter.convert(jwtConRol(null));

        assertThat(roles(auth)).isEmpty();
    }

    /** Spring Security 7 agrega FACTOR_BEARER por su cuenta; aquí solo nos importan los roles. */
    private static List<String> roles(AbstractAuthenticationToken auth) {
        return auth.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .filter(autoridad -> autoridad.startsWith("ROLE_"))
            .toList();
    }

    private static Jwt jwtConRol(String rol) {
        var builder = Jwt.withTokenValue("token-de-prueba")
            .header("alg", "HS256")
            .subject(USUARIO)
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plusSeconds(600));
        if (rol != null) {
            builder.claim("role", rol);
        }
        return builder.build();
    }
}
