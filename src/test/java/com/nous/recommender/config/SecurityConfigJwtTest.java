package com.nous.recommender.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.PlainJWT;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

class SecurityConfigJwtTest {

    private static final String SECRETO = "k".repeat(64);
    private static final String ISSUER = "nous-api-core";
    private static final String USUARIO = "11111111-1111-1111-1111-111111111111";

    private final JwtDecoder decoder =
        new SecurityConfig().jwtDecoder(new JwtProperties(SECRETO, ISSUER));

    @Test
    void aceptaUnTokenValido() throws Exception {
        String token = firmar(JWSAlgorithm.HS256, SECRETO, claimsValidos().build());

        Jwt jwt = decoder.decode(token);

        assertThat(jwt.getSubject()).isEqualTo(USUARIO);
        assertThat(jwt.getClaimAsString("role")).isEqualTo("Student");
    }

    @Test
    void rechazaUnaFirmaDeOtroSecreto() throws Exception {
        String token = firmar(JWSAlgorithm.HS256, "x".repeat(64), claimsValidos().build());

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rechazaUnTokenExpirado() throws Exception {
        var claims = claimsValidos()
            .expirationTime(Date.from(Instant.now().minus(Duration.ofMinutes(5))))
            .build();
        String token = firmar(JWSAlgorithm.HS256, SECRETO, claims);

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rechazaUnEmisorDistinto() throws Exception {
        var claims = claimsValidos().issuer("otro-sistema").build();
        String token = firmar(JWSAlgorithm.HS256, SECRETO, claims);

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rechazaOtroAlgoritmoAunqueElSecretoSeaElCorrecto() throws Exception {
        String token = firmar(JWSAlgorithm.HS512, SECRETO, claimsValidos().build());

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rechazaUnTokenSinFirma() {
        String token = new PlainJWT(claimsValidos().build()).serialize();

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rechazaUnTokenSinExpiracion() throws Exception {
        var claims = new JWTClaimsSet.Builder()
            .subject(USUARIO).issuer(ISSUER).claim("role", "Student").build();
        String token = firmar(JWSAlgorithm.HS256, SECRETO, claims);

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rechazaUnTokenSinUsuario() throws Exception {
        var claims = new JWTClaimsSet.Builder()
            .issuer(ISSUER)
            .expirationTime(Date.from(Instant.now().plus(Duration.ofMinutes(10))))
            .build();
        String token = firmar(JWSAlgorithm.HS256, SECRETO, claims);

        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rechazaTextoQueNoEsUnToken() {
        assertThatThrownBy(() -> decoder.decode("esto-no-es-un-token"))
            .isInstanceOf(JwtException.class);
    }

    private static JWTClaimsSet.Builder claimsValidos() {
        return new JWTClaimsSet.Builder()
            .subject(USUARIO)
            .issuer(ISSUER)
            .expirationTime(Date.from(Instant.now().plus(Duration.ofMinutes(10))))
            .claim("role", "Student");
    }

    private static String firmar(JWSAlgorithm algoritmo, String secreto, JWTClaimsSet claims)
        throws JOSEException {
        var jwt = new SignedJWT(new JWSHeader(algoritmo), claims);
        jwt.sign(new MACSigner(secreto.getBytes(StandardCharsets.UTF_8)));
        return jwt.serialize();
    }
}
