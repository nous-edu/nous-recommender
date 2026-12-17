package com.nous.recommender.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;

class SecurityErrorHandlerTest {

    private final SecurityErrorHandler handler = new SecurityErrorHandler();

    @Test
    void respondeNoAutenticadoConElFormatoDelEquipo() throws Exception {
        var response = new MockHttpServletResponse();

        handler.commence(new MockHttpServletRequest(), response, new BadCredentialsException("x"));

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentType()).startsWith("application/json");
        assertThat(response.getHeader("WWW-Authenticate")).isEqualTo("Bearer");
        assertThat(response.getContentAsString())
            .isEqualTo("{\"error\":\"no_autenticado\",\"message\":\"Falta el token o no es válido\"}");
    }

    @Test
    void noFiltraElDetalleInternoDeLaExcepcion() throws Exception {
        var response = new MockHttpServletResponse();

        handler.commence(new MockHttpServletRequest(), response,
            new BadCredentialsException("firma invalida en el servidor interno"));

        assertThat(response.getContentAsString()).doesNotContain("firma invalida");
    }

    @Test
    void respondeAccesoDenegadoConElFormatoDelEquipo() throws Exception {
        var response = new MockHttpServletResponse();

        handler.handle(new MockHttpServletRequest(), response, new AccessDeniedException("x"));

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getContentAsString())
            .isEqualTo("{\"error\":\"acceso_denegado\",\"message\":\"No tienes permiso para esta acción\"}");
    }
}
