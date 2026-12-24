# Testing Patterns

> Código analizado: `0a24d34d2244e2dbf925fd985b452dcc5821001f` · Skill: `acquire-codebase-knowledge@0205208ddd355a41ddf4936838748f74047f08fa`

## Core Sections (Required)

### 1) Test Stack and Commands

- Primary test framework: JUnit 5 (`org.junit.jupiter.api.Test`, TransferServiceTest.java:16). Versión gestionada por Spring Boot 3.4.3 (pom.xml:3, 11); la versión exacta no figura en el repositorio [TODO].
- Assertion/mocking tools: AssertJ (`Assertions.assertThat`, TransferServiceTest.java:3), Mockito (`ArgumentMatchers`, `Mockito.doThrow`, `verify`, TransferServiceTest.java:4-10) y `@MockitoBean` (TransferServiceTest.java:19, 25).
- Commands (no ejecutados en esta sesión):

```bash
mvn test                                  # todos los tests
mvn -Dtest=TransferServiceTest test       # un test (sin tests unitarios separados)
# Integración/E2E: [TODO] no hay perfil ni suite separada
# Cobertura: [TODO] no configurada (sin JaCoCo en pom.xml)
```

### 2) Test Layout

- Test file placement pattern: `src/test/java/com/example/bank/payment/`, en el mismo paquete raíz que el código principal.
- Naming convention: `<Clase>Test.java`.
- Setup files and where they run: no hay clases de configuración ni `src/test/resources/`. El contexto se crea con `@SpringBootTest` directamente en la clase (TransferServiceTest.java:22).

### 3) Test Scope Matrix

| Scope | Covered? | Typical target | Notes |
|-------|----------|----------------|-------|
| Unit | no | Lógica de `TransferService` sin Spring | No hay tests unitarios puros |
| Integration | sí, parcial | `TransferService` + `TransferRepository` + H2 en memoria | Dos escenarios de `@SpringBootTest` (TransferServiceTest.java:28, 46) |
| E2E / HTTP | no | `TransferController` (validación, códigos 200/202, 404) | No hay `@WebMvcTest` ni tests de API |

Escenarios no cubiertos por ningún test (todos en TransferService.java): `REVIEW` (77-80), `REJECTED` por validación de cuentas (68-74) o por riesgo (81-84), 400 por cuentas iguales (32), 409 por ID reutilizado (33-39), 409 de débito que pasa a `REJECTED` (50-51), y consultas por cliente (TransferService.java:28).

### 4) Mocking and Isolation Strategy

- Mocking approach: `@MockitoBean BankingClient client` (TransferServiceTest.java:25). Las respuestas se definen con `when(...)` por test (29-31, 47-49).
- Isolation guarantees: H2 en memoria `payments-test` con `DB_CLOSE_DELAY=-1` (TransferServiceTest.java:22). El contexto y la base de datos se comparten entre tests de la misma clase. No hay `@Transactional`, `@DirtiesContext` ni limpieza explícita. Cada test usa un ID distinto (`T1` en líneas 34 y 38, `T2` en líneas 52 y 55), pero esto no está forzado por ningún mecanismo.
- Common failure mode in tests: dependencia del orden o del estado compartido de H2 si se añaden tests con el mismo ID. Los dos tests verifican `book` y `notifyCompleted` con `verify(client, times(n))` (TransferServiceTest.java:40-42, 57-58), así que añadir llamadas rompe las aserciones.

### 5) Coverage and Quality Signals

- Coverage tool + threshold: [TODO]. No hay JaCoCo ni umbral.
- Current reported coverage: [TODO].
- Known gaps/flaky areas:
  - Solo dos tests (TransferServiceTest.java:28 y 46), ambos de ruta feliz con reintentos.
  - Sin tests del controlador ni de validación (TransferController.java:26-31).
  - Sin tests de los estados `REVIEW`, `REJECTED` ni de conflicto de ID.
  - Sin tests de `TransferRepository`.
  - No se detecta inestabilidad. No hay anotaciones de test marcadas como ignoradas.
  - No hay workflow de CI que ejecute `mvn test`. Los workflows de `.github/workflows/` son `generate-codebase-knowledge.md` y `publish-codebase-docs.yml`, ninguno ejecuta tests. [ASK USER]

### 6) Evidence

- pom.xml (dependencia `spring-boot-starter-test`, línea 11)
- src/test/java/com/example/bank/payment/TransferServiceTest.java
- src/main/resources/application.properties (la base de tests se define en la propia clase, no en la configuración)
- `ls .github/workflows` (sin workflow de tests)
- Scan: "PERFORMANCE & TESTING" (sin configuración de rendimiento ni de tests)
