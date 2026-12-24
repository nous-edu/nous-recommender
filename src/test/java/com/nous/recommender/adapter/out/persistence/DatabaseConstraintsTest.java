package com.nous.recommender.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nous.recommender.IntegrationTestBase;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** Comprueba que PostgreSQL rechaza datos imposibles. Cada prueba se deshace sola (@Transactional). */
@Transactional
class DatabaseConstraintsTest extends IntegrationTestBase {

    private static final UUID USUARIO = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Autowired
    private JdbcTemplate jdbc;

    // ---------- question ----------

    @Test
    void rechazaUnAreaQueNoEsRiasec() {
        assertThatThrownBy(() -> jdbc.update(
            "insert into recommender.question (code, area, text, position) values ('X1', 'X', 'x', 100)"))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rechazaUnCodeQueNoEmpiezaConLaLetraDeSuArea() {
        assertThatThrownBy(() -> jdbc.update(
            "insert into recommender.question (code, area, text, position) values ('I9', 'R', 'x', 100)"))
            .isInstanceOf(DataIntegrityViolationException.class)
            .hasMessageContaining("question_code_valido");
    }

    @Test
    void rechazaUnCodeRepetido() {
        assertThatThrownBy(() -> jdbc.update(
            "insert into recommender.question (code, area, text, position) values ('R1', 'R', 'x', 100)"))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rechazaUnaPosicionRepetida() {
        assertThatThrownBy(() -> jdbc.update(
            "insert into recommender.question (code, area, text, position) values ('R9', 'R', 'x', 1)"))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    // ---------- question_option ----------

    @Test
    void rechazaUnaOpcionConValorFueraDeCeroACuatro() {
        int r1 = idPregunta("R1");

        assertThatThrownBy(() -> jdbc.update(
            "insert into recommender.question_option (question_id, text, value, position) values (?, 'x', 5, 9)", r1))
            .isInstanceOf(DataIntegrityViolationException.class)
            .hasMessageContaining("option_value_en_rango");
    }

    @Test
    void rechazaDosOpcionesConElMismoValorEnUnaPregunta() {
        int r1 = idPregunta("R1");

        assertThatThrownBy(() -> jdbc.update(
            "insert into recommender.question_option (question_id, text, value, position) values (?, 'x', 0, 9)", r1))
            .isInstanceOf(DataIntegrityViolationException.class)
            .hasMessageContaining("option_value_valido");
    }

    @Test
    void rechazaUnaOpcionDeUnaPreguntaQueNoExiste() {
        assertThatThrownBy(() -> jdbc.update(
            "insert into recommender.question_option (question_id, text, value, position) values (99999, 'x', 0, 9)"))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    // ---------- test_attempt ----------

    @Test
    void aceptaUnIntentoValidoYUnPerfilPlano() {
        crearIntento(10, "RI");
        crearIntento(15, "");

        assertThat(contar("test_attempt")).isEqualTo(2);
    }

    @Test
    void rechazaUnPuntajeMayorA24() {
        assertThatThrownBy(() -> crearIntento(25, "RI"))
            .isInstanceOf(DataIntegrityViolationException.class)
            .hasMessageContaining("attempt_puntajes_validos");
    }

    @Test
    void rechazaUnPuntajeNegativo() {
        assertThatThrownBy(() -> crearIntento(-1, "RI"))
            .isInstanceOf(DataIntegrityViolationException.class)
            .hasMessageContaining("attempt_puntajes_validos");
    }

    @Test
    void rechazaAreasPrincipalesQueNoSonRiasec() {
        assertThatThrownBy(() -> crearIntento(10, "XY"))
            .isInstanceOf(DataIntegrityViolationException.class)
            .hasMessageContaining("attempt_top_areas_validas");
    }

    @Test
    void rechazaMasDeTresAreasPrincipales() {
        assertThatThrownBy(() -> crearIntento(10, "RIAS"))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rechazaUnIntentoSinUsuario() {
        assertThatThrownBy(() -> jdbc.update(
            "insert into recommender.test_attempt (id, user_id, score_r, score_i, score_a, score_s, score_e, score_c, top_areas) "
                + "values (?, null, 10, 10, 10, 10, 10, 10, '')", UUID.randomUUID()))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    // ---------- attempt_answer ----------

    @Test
    void aceptaUnaRespuestaConUnaOpcionDeSuPropiaPregunta() {
        UUID intento = crearIntento(10, "RI");

        responder(intento, idPregunta("R1"), idOpcion("R1", 3));

        assertThat(contar("attempt_answer")).isEqualTo(1);
    }

    @Test
    void rechazaUnaRespuestaConUnaOpcionDeOtraPregunta() {
        UUID intento = crearIntento(10, "RI");
        int preguntaR1 = idPregunta("R1");
        int opcionDeI1 = idOpcion("I1", 3);

        assertThatThrownBy(() -> responder(intento, preguntaR1, opcionDeI1))
            .isInstanceOf(DataIntegrityViolationException.class)
            .hasMessageContaining("attempt_answer");
    }

    @Test
    void rechazaResponderDosVecesLaMismaPregunta() {
        UUID intento = crearIntento(10, "RI");
        int pregunta = idPregunta("R1");
        responder(intento, pregunta, idOpcion("R1", 3));

        assertThatThrownBy(() -> responder(intento, pregunta, idOpcion("R1", 4)))
            .isInstanceOf(DataIntegrityViolationException.class)
            .hasMessageContaining("attempt_answer_pkey");
    }

    @Test
    void borrarUnIntentoBorraSusRespuestas() {
        UUID intento = crearIntento(10, "RI");
        responder(intento, idPregunta("R1"), idOpcion("R1", 3));
        responder(intento, idPregunta("I1"), idOpcion("I1", 2));

        jdbc.update("delete from recommender.test_attempt where id = ?", intento);

        assertThat(contar("attempt_answer")).isZero();
    }

    // ---------- ayudas ----------

    private UUID crearIntento(int puntajeR, String areasPrincipales) {
        UUID id = UUID.randomUUID();
        jdbc.update("insert into recommender.test_attempt "
                + "(id, user_id, score_r, score_i, score_a, score_s, score_e, score_c, top_areas) "
                + "values (?, ?, ?, 10, 10, 10, 10, 10, ?)",
            id, USUARIO, puntajeR, areasPrincipales);
        return id;
    }

    private void responder(UUID intento, int pregunta, int opcion) {
        jdbc.update("insert into recommender.attempt_answer (attempt_id, question_id, option_id) values (?, ?, ?)",
            intento, pregunta, opcion);
    }

    private int idPregunta(String code) {
        return jdbc.queryForObject("select id from recommender.question where code = ?", Integer.class, code);
    }

    private int idOpcion(String code, int valor) {
        return jdbc.queryForObject(
            "select o.id from recommender.question_option o join recommender.question q on q.id = o.question_id "
                + "where q.code = ? and o.value = ?", Integer.class, code, valor);
    }

    private int contar(String tabla) {
        return jdbc.queryForObject("select count(*) from recommender." + tabla, Integer.class);
    }
}
