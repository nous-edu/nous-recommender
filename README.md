# rumbo-recommender

Servicio de **Rumbo** para el test vocacional y la recomendación de carreras.

| | |
|---|---|
| **Stack** | Java 21 · Spring Boot 3 · Spring Web · Data JPA · Security (JWT) · Flyway · PostgreSQL · JUnit 5 · ArchUnit · arquitectura hexagonal |
| **Despliegue** | Azure App Service · Azure Database for PostgreSQL (`.github/workflows/deploy.yml`) |
| **Equipo** | `java` — JV-1 |
| **Puerto local** | 8081 |
| **Contrato** | [02-arquitectura.md](https://github.com/rumbo-edu/rumbo-docs/blob/develop/02-arquitectura.md#rumbo-recommender) |

## Cómo funciona
1. El estudiante responde preguntas; cada opción suma puntos a una o más áreas **RIASEC**
   (Realista, Investigador, Artístico, Social, Emprendedor, Convencional).
2. Se calcula el puntaje por área y se toman las 2–3 más altas.
3. Se consultan en `rumbo-api-core` las carreras cuyo código RIASEC coincide y se ordenan por afinidad.

## Arquitectura hexagonal
```
com.rumbo.recommender
├── domain/            modelo RIASEC y ScoringPolicy (Java puro)
├── application/       port/in (casos de uso), port/out (puertos), service (implementación)
├── adapter/in/web     controladores REST
├── adapter/out/       persistence (JPA, esquema recommender) · coreapi (cliente de rumbo-api-core)
└── config/            composición de beans y seguridad JWT
```
Guía completa: [03-arquitectura-hexagonal.md](https://github.com/rumbo-edu/rumbo-docs/blob/develop/03-arquitectura-hexagonal.md)

## Endpoints
| Método | Ruta | Rol |
|--------|------|-----|
| GET | `/api/test/questions` | público |
| POST | `/api/test/attempts` | Student |
| GET | `/api/test/attempts/me` | Student |
| GET | `/actuator/health` | público |

## Correr en local
```bash
# Base de datos desde rumbo-infra: docker compose up -d postgres
./mvnw spring-boot:run
./mvnw verify      # compila y corre pruebas
```

Antes de contribuir lee [CONTRIBUTING.md](CONTRIBUTING.md).
