package com.nous.recommender;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Base de las pruebas de integración: una sola PostgreSQL temporal para toda la ejecución
 * (misma versión mayor que nous-infra). La apaga Testcontainers al terminar.
 */
@SpringBootTest(properties = {
    "nous.security.jwt.secret=0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
    "nous.security.jwt.issuer=nous-api-core"})
@AutoConfigureMockMvc
public abstract class IntegrationTestBase {

    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17");

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void conectarALaBaseTemporal(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }
}
