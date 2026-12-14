# AGENTS.md · nous-recommender

Instrucciones para asistentes de IA (Claude Code, GitHub Copilot, Cursor, Codex) que trabajen en este repo.
Las personas también deberían leerlo: resume las reglas que más se rompen.

**Proyecto:** Nous, plataforma de orientación vocacional (estudiante busca carrera → ve universidades y programas).
**Este repo:** Java 21 · Spring Boot 4 · Spring Data JPA · Flyway · Spring Security (JWT) · JUnit 5 · ArchUnit.

## Reglas para todo el proyecto

1. **Lee antes de cambiar código:** [03-arquitectura-hexagonal.md](https://github.com/nous-edu/nous-docs/blob/develop/03-arquitectura-hexagonal.md), [04-equipo-y-responsabilidades.md](https://github.com/nous-edu/nous-docs/blob/develop/04-equipo-y-responsabilidades.md) y [07-convenciones-de-codigo.md](https://github.com/nous-edu/nous-docs/blob/develop/07-convenciones-de-codigo.md).
2. **Solo toca las carpetas del issue en el que trabajas.** Cada carpeta tiene un dueño (ver `.github/CODEOWNERS`). Si hace falta cambiar algo de otro, dilo en vez de hacerlo.
3. **Contratos de API:** respeta los ejemplos de [api/contratos](https://github.com/nous-edu/nous-docs/blob/develop/api/contratos/README.md) (nombres en `camelCase`, fechas ISO UTC, dinero como entero en COP, errores `ProblemDetails`, JWT HS256 con claim `role`). No cambies un contrato sin que el humano lo confirme.
4. **Nunca escribas secretos** (contraseñas, `JWT_SECRET`, API keys, cadenas de conexión reales) en código, pruebas, commits ni documentación. Usa variables de entorno y actualiza `.env.example` con valores falsos.
5. **No edites migraciones ya mergeadas.** Para cambiar la base de datos crea una migración nueva.
6. **Pruebas:** todo caso de uso nuevo lleva su prueba. Antes de terminar, corre los mismos comandos que el CI (abajo) y asegúrate de que pasan.
7. **Git:** rama `feature/<n>-descripcion` desde `develop`; commits con Conventional Commits en español (`feat(catalogo): filtrar programas por ciudad`); PR a `develop` con `Closes #<n>`. No hagas push a `main` ni a `develop`, ni merge de PRs.
8. **No agregues dependencias** sin que el humano lo pida (una dependencia nueva por PR).
9. **No inventes:** si un endpoint, campo o regla no está en la documentación o en el issue, pregunta.
10. Escribe en **español** los mensajes de commit, comentarios y textos de la interfaz.

## Arquitectura de este repo

```
com.nous.recommender.domain.model       Question, AnswerOption, RiasecArea, TestAttempt. Java puro.
com.nous.recommender.domain.service     ScoringPolicy (calcula el perfil)
com.nous.recommender.application.port.in   GetQuestionsUseCase, SubmitTestUseCase, GetMyAttemptsUseCase
com.nous.recommender.application.port.out  QuestionRepositoryPort, AttemptRepositoryPort, CareerCatalogPort
com.nous.recommender.application.service   implementaciones de los casos de uso
com.nous.recommender.adapter.in.web        controladores y dto/
com.nous.recommender.adapter.out.persistence  entidades JPA y repositorios Spring Data
com.nous.recommender.adapter.out.coreapi      cliente REST de nous-api-core
com.nous.recommender.config                BeanConfig (raíz de composición), SecurityConfig
```

- **El dominio no lleva anotaciones** de Spring ni de JPA. Las entidades JPA viven en `adapter.out.persistence` y se convierten al modelo del dominio. `ArchitectureTest` lo verifica.
- Tablas en el esquema `recommender`, **solo por Flyway** (`src/main/resources/db/migration/V<n>__descripcion.sql`); `ddl-auto` es `validate`.
- El JWT de api-core se valida en `SecurityConfig` (HS256, claim `role` → `ROLE_<rol>`).
- Mientras api-core no tenga `GET /api/careers`, `CareerCatalogPort` usa un adaptador falso.

## Comandos (los mismos del CI)

```bash
./mvnw -B verify   # necesita Docker abierto (Testcontainers)
```
