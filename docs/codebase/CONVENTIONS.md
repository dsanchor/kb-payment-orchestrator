# Coding Conventions

> Código analizado: `ff081ae9d387d9791783fa4cf320557007eed6f3` · Skill: `acquire-codebase-knowledge@0205208ddd355a41ddf4936838748f74047f08fa`

## Core Sections (Required)

### 1) Naming Rules

| Item | Rule | Example | Evidence |
|------|------|---------|----------|
| Files | PascalCase, un tipo por fichero, sufijo `Test` para tests | `TransferService.java`, `TransferServiceTest.java` | src/main/java/com/example/bank/payment/service/TransferService.java; src/test/java/com/example/bank/payment/TransferServiceTest.java |
| Functions/methods | camelCase, verbos o frases | `submit`, `processSteps`, `forCustomer` | TransferService.java:25, 30, 64 |
| Types/interfaces | PascalCase; DTO como `record` anidado | `TransferRequest`, `MovementRequest`, `AccountInfo` | TransferController.java:26; BankingClient.java:15-19 |
| Constants/env vars | Enum en UPPER_SNAKE. Config en `kebab-case` con puntos | `PENDING_DEBIT`; `bank.services.accounts-url` | Transfer.java:16; application.properties:6-8 |
| Logger | Campo `private static final` en minúsculas (`log`); no sigue la convención de constantes de Java | `log` | TransferService.java:18 |
| Tabla | Nombre explícito en snake_case | `payment_transfers` | Transfer.java:14 |
| Nombres de test | Frase en camelCase que describe el comportamiento | `retriesNotificationWithoutRebookingTransfer` | TransferServiceTest.java:28, 46 |

### 2) Formatting and Linting

- Formatter: [TODO]. No hay configuración de formato en el repositorio.
- Linter: [TODO]. No hay configuración de lint en el repositorio.
- Estilo observado: imports explícitos y agrupados por bloque sin líneas en blanco intermedias (TransferController.java:3-21), varias sentencias por línea en métodos cortos (Transfer.java:37-38; BankingClient.java:46) y expresiones de condición multilínea con `||` al inicio de línea (TransferService.java:37-38; 68-71).
- Run commands: [TODO].

### 3) Import and Module Conventions

- Import grouping/order: bloque estático primero y luego paquetes del proyecto y de librerías, ordenados alfabéticamente (TransferServiceTest.java:3-20). En el código principal no hay líneas en blanco entre grupos (TransferController.java:3-21).
- Alias vs relative import policy: no aplica. No hay alias. Todos los imports son absolutos y explícitos.
- Public exports/barrel policy: no aplica en Java. Cada clase pública vive en su paquete.
- Uso de `var`: sí, para variables locales (TransferService.java:66-67; BankingClient.java:29).

### 4) Error and Logging Conventions

- Error strategy by layer:
  - Servicio: lanza `ResponseStatusException` con el estado HTTP (TransferService.java:26, 32, 39).
  - Upstream: `process` captura `RestClientResponseException` y `RestClientException`, y traduce el fallo a un `reason` persistido (TransferService.java:47-60).
  - Cliente: lanza `RestClientException` si la respuesta es nula o incompleta (BankingClient.java:39, 46).
  - Controlador: no captura excepciones. No hay `@ControllerAdvice` (búsqueda sin resultados).
- Logging style and required context fields: SLF4J con `LoggerFactory` (TransferService.java:8-9, 18). Mensajes con placeholders `{}`, y el ID de la transferencia siempre es el primer argumento (TransferService.java:49, 58).
- Sensitive-data redaction rules: [TODO]. No hay reglas definidas. Solo el log de TransferService.java:58 incluye `ex.getMessage()` del upstream, sin filtrar.

### 5) Testing Conventions

- Test file naming/location rule: `*Test.java` en `src/test/java/` con el mismo paquete raíz que el código (TransferServiceTest.java:1).
- Mocking strategy norm: `@MockitoBean` para el cliente HTTP y el contexto real para el servicio (TransferServiceTest.java:22-25). Los escenarios de fallo se describen con `doThrow(...).doNothing()` (TransferServiceTest.java:32, 50).
- Coverage expectation: [TODO]. No hay umbral configurado.

### 6) Evidence

- src/main/java/com/example/bank/payment/service/TransferService.java (ejemplo representativo: errores, logging, estados)
- src/main/java/com/example/bank/payment/api/TransferController.java (DTO como `record`, validación)
- src/main/java/com/example/bank/payment/domain/Transfer.java (enums, transiciones)
- src/test/java/com/example/bank/payment/TransferServiceTest.java (nombres de test, mocks)
- src/main/resources/application.properties (claves de configuración)
- Scan: "LINTING AND FORMATTING CONFIG" (sin resultados)
