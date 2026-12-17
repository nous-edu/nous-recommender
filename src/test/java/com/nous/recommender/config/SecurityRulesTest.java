package com.nous.recommender.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(controllers = SecurityRulesTest.RutasDePrueba.class)
@Import({SecurityConfig.class, SecurityRulesTest.RutasDePrueba.class})
@TestPropertySource(properties = {
    "nous.security.jwt.secret=" + SecurityRulesTest.SECRETO,
    "nous.security.jwt.issuer=" + SecurityRulesTest.ISSUER})
class SecurityRulesTest {

    static final String SECRETO = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
    static final String ISSUER = "nous-api-core";
    private static final String USUARIO = "11111111-1111-1111-1111-111111111111";

    @Autowired
    private MockMvc mvc;

    /** Rutas falsas: solo sirven para comprobar las reglas de seguridad. */
    @RestController
    static class RutasDePrueba {
        @GetMapping("/actuator/health")
        String health() { return "UP"; }

        @GetMapping("/api/test/questions")
        String preguntas() { return "ok"; }

        @PostMapping("/api/test/attempts")
        String enviar() { return "ok"; }

        @GetMapping("/api/test/attempts/me")
        String historial() { return "ok"; }

        @GetMapping("/api/admin/secreto")
        String noListada() { return "ok"; }
    }

    @Test
    void healthYPreguntasSonPublicos() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mvc.perform(get("/api/test/questions")).andExpect(status().isOk());
    }

    @Test
    void sinTokenEnRutaProtegidaDa401ConElFormatoDelEquipo() throws Exception {
        mvc.perform(post("/api/test/attempts"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.error").value("no_autenticado"));
    }

    @Test
    void tokenFalsoDa401() throws Exception {
        mvc.perform(post("/api/test/attempts").header("Authorization", "Bearer abc.def.ghi"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.error").value("no_autenticado"));
    }

    @Test
    void tokenFirmadoConOtroSecretoDa401() throws Exception {
        String token = token("Student", "x".repeat(64), Duration.ofMinutes(10));

        mvc.perform(post("/api/test/attempts").header("Authorization", "Bearer " + token))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenExpiradoDa401() throws Exception {
        String token = token("Student", SECRETO, Duration.ofMinutes(-5));

        mvc.perform(post("/api/test/attempts").header("Authorization", "Bearer " + token))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void studentPuedeEnviarElTestYVerSuHistorial() throws Exception {
        String token = token("Student", SECRETO, Duration.ofMinutes(10));

        mvc.perform(post("/api/test/attempts").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
        mvc.perform(get("/api/test/attempts/me").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"University", "Admin", "student", "Hacker"})
    void otrosRolesDan403(String rol) throws Exception {
        String token = token(rol, SECRETO, Duration.ofMinutes(10));

        mvc.perform(post("/api/test/attempts").header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.error").value("acceso_denegado"));
        mvc.perform(get("/api/test/attempts/me").header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
    }

    @Test
    void rutasNoListadasEstanCerradasParaTodos() throws Exception {
        String token = token("Student", SECRETO, Duration.ofMinutes(10));

        mvc.perform(get("/api/admin/secreto")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/secreto").header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
    }

    @Test
    void unMetodoNoListadoEstaCerradoAunqueLaRutaExista() throws Exception {
        String token = token("Student", SECRETO, Duration.ofMinutes(10));

        mvc.perform(get("/api/test/attempts").header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
    }

    private static String token(String rol, String secreto, Duration vigencia) throws JOSEException {
        var claims = new JWTClaimsSet.Builder()
            .subject(USUARIO)
            .issuer(ISSUER)
            .expirationTime(Date.from(Instant.now().plus(vigencia)))
            .claim("role", rol)
            .build();
        var jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        jwt.sign(new MACSigner(secreto.getBytes(StandardCharsets.UTF_8)));
        return jwt.serialize();
    }
}
