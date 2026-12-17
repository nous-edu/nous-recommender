package com.nous.recommender;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(properties = {
    "nous.security.jwt.secret=0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
    "nous.security.jwt.issuer=nous-api-core"})
@AutoConfigureMockMvc
@Testcontainers
class RecommenderApplicationTests {

    // Misma versión mayor que nous-infra. La base se crea y se destruye con la prueba.
    @Container
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @DynamicPropertySource
    static void conectarALaBaseTemporal(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void laAplicacionArranca() {
        // Si el contexto no levanta (Flyway, JPA, seguridad), esta prueba falla.
    }

    @Test
    void flywayCreaElEsquemaRecommender() {
        Integer esquemas = jdbc.queryForObject(
            "select count(*) from information_schema.schemata where schema_name = 'recommender'",
            Integer.class);

        assertThat(esquemas).isEqualTo(1);
    }

    @Test
    void elHealthCheckResponde() throws Exception {
        mvc.perform(get("/actuator/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void actuatorNoExponeNadaMasQueHealth() throws Exception {
        mvc.perform(get("/actuator/env")).andExpect(status().isUnauthorized());
    }
}
