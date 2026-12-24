# Codebase Structure

> Código analizado: `5a1c4d8a9844031a2d2801ad206af3cbad825ff6` · Skill: `acquire-codebase-knowledge@0205208ddd355a41ddf4936838748f74047f08fa`

## Core Sections (Required)

### 1) Top-Level Map

| Path | Purpose | Evidence |
|------|---------|----------|
| `src/main/java/com/example/bank/payment/` | Código de producción, paquete raíz `com.example.bank.payment` (6 ficheros Java) | `git ls-files` |
| `src/main/resources/` | `application.properties`: puerto, H2 y URLs de servicios | src/main/resources/application.properties:1-8 |
| `src/test/java/com/example/bank/payment/` | Un único fichero de test (`TransferServiceTest`) | src/test/java/com/example/bank/payment/TransferServiceTest.java |
| `pom.xml` | Build Maven (Java 17, Spring Boot 3.4.3) | pom.xml:3-5 |
| `docs/codebase/` | Siete documentos generados por el skill `acquire-codebase-knowledge`. Se regeneran en cada ejecución | `git ls-files docs` |
| `docs/graph/` | `RELATIONSHIPS.md`, generado por el skill `map-repository-relationships`. En el commit analizado el directorio estaba vacío | `ls -la docs/graph` |
| `.github/workflows/` | `generate-codebase-knowledge.md` y su lock generado `.lock.yml`; `publish-codebase-docs.yml` (publicación en Azure Blob) | `git ls-files .github`; .gitattributes:1 |
| `.github/skills/acquire-codebase-knowledge/` | Skill instalado para esta ejecución. Sin seguimiento en git (`git status` muestra `??`) | `git status --short` |
| `.github/skills/map-repository-relationships/` | Skill instalado para esta ejecución. Sin seguimiento en git | `git status --short` |
| `.github/skills/agentic-workflows/` | Skill `SKILL.md` versionado en git | `git ls-files` |
| `.github/aw/actions-lock.json` | Lock de acciones de gh-aw | .github/aw/actions-lock.json |
| `.vscode/settings.json` | Solo activa el soporte de markdown de Copilot | .vscode/settings.json:1-5 |
| `.gitattributes` | Marca `.github/workflows/*.lock.yml` como `linguist-generated` | .gitattributes:1 |

No hay README, `.gitignore`, Dockerfile ni directorio `tests/` a nivel raíz.

### 2) Entry Points

- Main runtime entry: `src/main/java/com/example/bank/payment/PaymentApplication.java:6-8` (`@SpringBootApplication` y `main`).
- Secondary entry points (worker/cli/jobs): NONE. No hay `@Scheduled`, listeners ni clases CLI (búsqueda sin resultados en `src/`).
- How entry is selected (script/config): no hay `<mainClass>` en pom.xml. `spring-boot-maven-plugin` (pom.xml:13) localiza la clase principal por defecto. Confirmación en despliegue: [TODO].

### 3) Module Boundaries

| Boundary | What belongs here | What must not be here |
|----------|-------------------|------------------------|
| `api/` (`TransferController`) | Mapeo HTTP, DTO `TransferRequest` con validaciones, código de respuesta 200/202 | Reglas de estado, llamadas HTTP externas, acceso a BD |
| `service/` (`TransferService`) | Máquina de estados de la transferencia, traducción de errores upstream, control de ID duplicado | Detalles de REST de servicios externos (están en `client/`). Observado: usa `ResponseStatusException` (TransferService.java:14, 26, 32, 39) |
| `client/` (`BankingClient`) | Adaptadores REST a los servicios accounts, risk y notifications; validación de respuestas | Decisiones de negocio sobre el estado de la transferencia |
| `domain/` (`Transfer`) | Entidad JPA `payment_transfers`, enums de estado, método `transition` | Llamadas externas, acceso al repositorio |
| `repository/` (`TransferRepository`) | Interfaz Spring Data `JpaRepository` con una consulta derivada | Lógica de negocio |

### 4) Naming and Organization Rules

- File naming pattern: PascalCase, un tipo público por fichero (`TransferService.java`, `BankingClient.java`, `TransferServiceTest.java`).
- Directory organization pattern: por capa técnica dentro del paquete de dominio (`api`, `service`, `client`, `domain`, `repository`), no por feature.
- Import aliasing or path conventions: no hay alias ni rutas especiales. Los imports son explícitos, sin comodines (TransferController.java:3-21).
- Ruta base de la API: `/api/v1/transfers` (TransferController.java:24).

### 5) Evidence

- `git ls-files` (ficheros rastreados en el commit analizado)
- pom.xml
- src/main/java/com/example/bank/payment/PaymentApplication.java
- src/main/resources/application.properties
- src/test/java/com/example/bank/payment/TransferServiceTest.java
- .gitattributes, .vscode/settings.json
