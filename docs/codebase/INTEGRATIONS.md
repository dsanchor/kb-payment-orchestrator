# External Integrations

> Código analizado: `0a24d34d2244e2dbf925fd985b452dcc5821001f` · Skill: `acquire-codebase-knowledge@0205208ddd355a41ddf4936838748f74047f08fa`

## Core Sections (Required)

### 1) Integration Inventory

Todas las llamadas salen de `BankingClient` (src/main/java/com/example/bank/payment/client/BankingClient.java). Las URL base vienen de `application.properties` (líneas 6-8) y apuntan a `localhost`.

| System | Type (API/DB/Queue/etc) | Purpose | Auth model | Criticality | Evidence |
|--------|---------------------------|---------|------------|-------------|----------|
| Servicio accounts | API REST (HTTP) | `GET /api/v1/accounts/{id}`: lectura de cuenta. `POST /api/v1/accounts/{id}/movements`: movimientos DEBIT/CREDIT | Ninguna en el código (sin cabeceras de autenticación) [ASK USER] | Alta: un fallo deja la transferencia en estado de reintento | BankingClient.java:36-41, 49-51; application.properties:6 |
| Servicio risk | API REST (HTTP) | `POST /api/v1/screenings`: decisión `APPROVED` / `REVIEW` / otra | Ninguna en el código [ASK USER] | Alta: sin respuesta no se decide la transferencia | BankingClient.java:43-47; application.properties:7 |
| Servicio notifications | API REST (HTTP) | `POST /api/v1/notifications`: evento `TRANSFER_COMPLETED` | Ninguna en el código [ASK USER] | Media: el fallo no revierte la transferencia (TransferService.java:56-60, 101) | BankingClient.java:52-55; application.properties:8 |
| H2 (embebida) | Base de datos en fichero | Persistencia de `payment_transfers` | Sin credenciales configuradas. Usuario y contraseña, si los hay, son los valores por defecto de Spring Boot [TODO] | Alta | pom.xml:10; application.properties:3 |

### 2) Data Stores

| Store | Role | Access layer | Key risk | Evidence |
|-------|------|--------------|----------|----------|
| H2 en fichero `./data/payment-orchestrator` | Almacén principal de transferencias | `TransferRepository` (JpaRepository) | Esquema generado con `ddl-auto=update`, sin migraciones. Un único fichero, sin replicación | application.properties:3-4; TransferRepository.java:7 |
| Tabla `payment_transfers` | Estado, importes y `version` de cada transferencia | Entidad `Transfer` | `version` para bloqueo optimista (Transfer.java:30). No hay índice declarado sobre `customerId` (Transfer.java:14-19) | Transfer.java:13-30 |

### 3) Secrets and Credentials Handling

- Credential sources: ninguna. No hay credenciales en el repositorio ni lectura de variables de entorno en `src/` (búsqueda `getenv` sin resultados).
- Hardcoding checks: las URL de servicios están en `application.properties` con `localhost` (líneas 6-8). Son valores locales, no secretos. No hay claves ni tokens en el código.
- Rotation or lifecycle notes: [TODO]. No hay mecanismo de credenciales hacia los servicios externos.

### 4) Reliability and Failure Behavior

- Retry/backoff behavior: no hay reintentos automáticos. Los reintentos son manuales: volver a enviar la misma transferencia con el mismo `id` reanuda el flujo (TransferServiceTest.java:28-42, 46-58).
- Timeout policy: conexión 2 s y lectura 3 s, configurados en el `JdkClientHttpRequestFactory` compartido (BankingClient.java:29-30).
- Circuit-breaker or fallback behavior: ninguno. Como fallback, los errores se convierten en `UPSTREAM_HTTP_<código>` o `UPSTREAM_UNAVAILABLE` con persistencia del estado (TransferService.java:47-60). Un 409 en el débito pasa a `REJECTED` (50-51).

### 5) Observability for Integrations

- Logging around external calls: sí, en TransferService.java:49 (respuesta HTTP de error) y 58 (upstream no disponible). No se registra la llamada correcta ni su latencia.
- Metrics/tracing coverage: no. No hay Actuator, Micrometer ni OpenTelemetry en pom.xml (búsqueda `actuator` sin resultados).
- Missing visibility gaps: sin métricas de latencia ni de errores por servicio; sin trazas distribuidas; sin endpoint de salud; sin logs de éxito en las llamadas.

### 6) CI/CD Integrations (fuera del runtime)

| System | Type | Purpose | Auth model | Evidence |
|--------|------|---------|------------|----------|
| Azure Blob Storage | Almacenamiento de objetos | `publish-codebase-docs.yml` sube cinco documentos (`ARCHITECTURE`, `CONVENTIONS`, `INTEGRATIONS`, `STACK`, `STRUCTURE`) al contenedor `github-knowledge` y `docs/graph/RELATIONSHIPS.md` al contenedor `graph-knowledge`. `TESTING.md` y `CONCERNS.md` no se publican. Solo en `main` | OIDC con `azure/login@v2`; nombres de cuenta y de cliente leídos de variables de repositorio (`vars.*`), sin valores en el código | .github/workflows/publish-codebase-docs.yml:3-14, 44, 46-48, 58, 81, 121, 132 |
| Skills de GitHub externos | Dependencia de tooling (no runtime) | `generate-codebase-knowledge.md` carga los skills `acquire-codebase-knowledge` y `map-repository-relationships` del repositorio `dsanchor/knowledge-base-poc`, fijados por SHA | Token de lectura opcional, comentado | .github/workflows/generate-codebase-knowledge.md:12-15 |

### 7) Evidence

- src/main/java/com/example/bank/payment/client/BankingClient.java
- src/main/java/com/example/bank/payment/service/TransferService.java (líneas 44-62 y 64-107)
- src/main/resources/application.properties
- pom.xml (dependencias, sin Actuator ni Security)
- Scan: "ENVIRONMENT VARIABLE TEMPLATES" (no hay `.env.example`), "CONTAINERS & ORCHESTRATION" (sin configuración)
