package com.nous.recommender;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

class RecommenderApplicationTests extends IntegrationTestBase {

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
