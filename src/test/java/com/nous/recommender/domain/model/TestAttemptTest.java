package com.nous.recommender.domain.model;

import static com.nous.recommender.domain.model.RiasecArea.CONVENTIONAL;
import static com.nous.recommender.domain.model.RiasecArea.INVESTIGATIVE;
import static com.nous.recommender.domain.model.RiasecArea.REALISTIC;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TestAttemptTest {

    private static final UUID ID = UUID.fromString("f0000000-0000-4000-8000-000000000700");
    private static final UUID USUARIO = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final Instant AHORA = Instant.parse("2026-12-14T16:00:00Z");

    private static Map<RiasecArea, Integer> puntajes(int r, int i, int a, int s, int e, int c) {
        var mapa = new EnumMap<RiasecArea, Integer>(RiasecArea.class);
        mapa.put(RiasecArea.REALISTIC, r);
        mapa.put(RiasecArea.INVESTIGATIVE, i);
        mapa.put(RiasecArea.ARTISTIC, a);
        mapa.put(RiasecArea.SOCIAL, s);
        mapa.put(RiasecArea.ENTERPRISING, e);
        mapa.put(RiasecArea.CONVENTIONAL, c);
        return mapa;
    }

    private static TestAttempt intento(Map<RiasecArea, Integer> puntajes, List<RiasecArea> principales) {
        return new TestAttempt(ID, USUARIO, AHORA, puntajes, principales, List.of(new AttemptAnswer(1, 3)));
    }

    @Test
    void creaUnIntentoValido() {
        var intento = intento(puntajes(14, 22, 6, 9, 7, 8), List.of(INVESTIGATIVE, REALISTIC));

        assertThat(intento.scoreOf(INVESTIGATIVE)).isEqualTo(22);
        assertThat(intento.topAreas()).containsExactly(INVESTIGATIVE, REALISTIC);
    }

    @Test
    void aceptaUnPerfilPlanoSinAreasPrincipales() {
        var intento = intento(puntajes(15, 15, 15, 15, 15, 15), List.of());

        assertThat(intento.topAreas()).isEmpty();
    }

    @Test
    void aceptaLosPuntajesLimite() {
        var intento = intento(puntajes(0, 24, 0, 0, 0, 0), List.of(INVESTIGATIVE));

        assertThat(intento.scoreOf(REALISTIC)).isZero();
        assertThat(intento.scoreOf(INVESTIGATIVE)).isEqualTo(24);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 25, 100})
    void rechazaPuntajesFueraDeRango(int puntaje) {
        assertThatThrownBy(() -> intento(puntajes(puntaje, 10, 10, 10, 10, 10), List.of()))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rechazaSiFaltaUnArea() {
        var incompletos = puntajes(10, 10, 10, 10, 10, 10);
        incompletos.remove(CONVENTIONAL);

        assertThatThrownBy(() -> intento(incompletos, List.of())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rechazaUnPuntajeNulo() {
        var conNulo = puntajes(10, 10, 10, 10, 10, 10);
        conNulo.put(CONVENTIONAL, null);

        assertThatThrownBy(() -> intento(conNulo, List.of())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rechazaMasDeTresAreasPrincipales() {
        var cuatro = List.of(REALISTIC, INVESTIGATIVE, RiasecArea.ARTISTIC, RiasecArea.SOCIAL);

        assertThatThrownBy(() -> intento(puntajes(10, 10, 10, 10, 10, 10), cuatro))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rechazaAreasPrincipalesRepetidas() {
        assertThatThrownBy(() -> intento(puntajes(10, 10, 10, 10, 10, 10), List.of(INVESTIGATIVE, INVESTIGATIVE)))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rechazaResponderDosVecesLaMismaPregunta() {
        var repetidas = List.of(new AttemptAnswer(1, 3), new AttemptAnswer(1, 4));

        assertThatThrownBy(() -> new TestAttempt(ID, USUARIO, AHORA, puntajes(10, 10, 10, 10, 10, 10), List.of(), repetidas))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void guardaCopiasInmutablesDeSusColecciones() {
        var original = puntajes(14, 22, 6, 9, 7, 8);
        var intento = intento(original, List.of(INVESTIGATIVE));

        original.put(INVESTIGATIVE, 0);

        assertThat(intento.scoreOf(INVESTIGATIVE)).isEqualTo(22);
        assertThatThrownBy(() -> intento.scores().put(REALISTIC, 0))
            .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> intento.topAreas().add(REALISTIC))
            .isInstanceOf(UnsupportedOperationException.class);
    }
}
