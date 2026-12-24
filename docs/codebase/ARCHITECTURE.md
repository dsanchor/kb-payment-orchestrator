# Architecture

> Código analizado: `4f050173d8d7c6a49fa7134f61cccfcb301f7b01` · Skill: `acquire-codebase-knowledge@0205208ddd355a41ddf4936838748f74047f08fa`

## Core Sections (Required)

### 1) Architectural Style

- Primary style: **por capas** (API → servicio → cliente HTTP / repositorio → entidad), dentro de un único proceso Spring Boot.
- Why this classification: los paquetes son `api`, `service`, `client`, `repository` y `domain` (src/main/java/com/example/bank/payment/). Las anotaciones `@RestController` (TransferController.java:23), `@Service` (TransferService.java:16), `@Component` (BankingClient.java:13), `@Entity` (Transfer.java:13) y la interfaz `TransferRepository` (TransferRepository.java:7) confirman la separación.
- Primary constraints:
  1. `TransferService.submit` es `synchronized` (TransferService.java:30). Todas las transferencias de una instancia se serializan.
  2. Las llamadas HTTP son síncronas dentro del flujo, con timeout de conexión de 2 s y de lectura de 3 s (BankingClient.java:29-30).
  3. No hay `@Transactional` en el código (búsqueda sin resultados). Cada `saveAndFlush` persiste en su propia transacción, según el comportamiento por defecto de Spring Data. Hay que comprobar esto antes de cambiar el flujo.

### 2) System Flow

```text
POST /api/v1/transfers -> TransferController.submit -> TransferService.submit -> processSteps -> BankingClient (accounts / risk / notifications) + TransferRepository -> 200 u 202
```

1. `TransferController.submit` valida el cuerpo con `@Valid` (TransferController.java:26-31, 35) y delega en el servicio (36-37).
2. `TransferService.submit` (TransferService.java:30-41) rechaza cuentas iguales (32). Crea la transferencia en `RECEIVED` o exige que los datos coincidan con la existente; si no coinciden, responde 409 (33-39).
3. `process` (44-62) ejecuta `processSteps` (64-107). En `RECEIVED` lee las dos cuentas (66-67), valida (68-74), consulta riesgo (76) y decide `REVIEW`, `REJECTED` o `PENDING_DEBIT` (77-87).
4. En `PENDING_DEBIT` llama a `book` sobre la cuenta origen con `operationId` `<id>-debit` (88-92) y pasa a `PENDING_CREDIT`. En `PENDING_CREDIT` abona la cuenta destino con `<id>-credit` (94-98) y pasa a `COMPLETED`.
5. Si está `COMPLETED` con notificación `PENDING`, envía la notificación y la marca como `ACCEPTED` (100-104).
6. Errores upstream: `process` conserva el estado y guarda un `reason` (`UPSTREAM_HTTP_<código>` o `UPSTREAM_UNAVAILABLE`) (47-60). Un 409 en `PENDING_DEBIT` pasa a `REJECTED` con `DEBIT_REJECTED` (50-51).
7. El controlador responde 202 si el estado es `RECEIVED`, `PENDING_DEBIT` o `PENDING_CREDIT`, y 200 en otro caso (TransferController.java:38-40).

### 3) Layer/Module Responsibilities

| Layer or module | Owns | Must not own | Evidence |
|-----------------|------|--------------|----------|
| api (`TransferController`) | Rutas, validación del DTO, código HTTP de respuesta | Transiciones de estado | TransferController.java:23-45 |
| service (`TransferService`) | Orquestación de estados, traducción de errores upstream, control de ID duplicado | Configuración HTTP de los servicios externos | TransferService.java:16-108 |
| client (`BankingClient`) | Adaptadores REST a accounts, risk y notifications; validación de respuestas nulas | Decisiones sobre el estado de la transferencia | BankingClient.java:13-55 |
| domain (`Transfer`) | Entidad JPA, enums de estado, `transition()` | Llamadas a servicios externos | Transfer.java:13-57 |
| repository (`TransferRepository`) | Acceso a `payment_transfers` (`findById`, `saveAndFlush`, consulta por cliente) | Lógica de negocio | TransferRepository.java:7-8 |

### 4) Reused Patterns

| Pattern | Where found | Why it exists |
|---------|-------------|---------------|
| Repository (Spring Data) | TransferRepository.java:7 | Acceso a datos sin SQL manual |
| Adapter (cliente REST) | BankingClient.java:13-55 | Aislar las tres APIs externas del servicio |
| DTO como `record` | TransferController.java:26-31; BankingClient.java:15-19 | Payloads inmutables |
| Máquina de estados con enum | Transfer.java:16, 40-42; TransferService.java:64-107 | Estados de la transferencia y reanudación tras fallos |
| Inyección por constructor | TransferService.java:21-23; BankingClient.java:25-28; TransferController.java:32-33 | DI de Spring; beans singleton por defecto |
| Clave de idempotencia aportada por el cliente | TransferController.java:26; TransferService.java:33-39 | Reintentos seguros con el mismo `id` |
| Bloqueo optimista | Transfer.java:30 (`@Version`) | Control de concurrencia de JPA. No hay manejo explícito de la excepción |

### 5) Known Architectural Risks

- **Bloqueo global con E/S dentro**: `synchronized` (TransferService.java:30) mantiene el monitor durante hasta seis llamadas HTTP por transferencia. Con los timeouts de BankingClient.java:29-30 el peor caso por petición es de unos 30 s (estimación a partir de los timeouts, no medida). Una instancia no procesa transferencias en paralelo y el bloqueo no protege entre instancias.
- **Efectos externos no atómicos**: los movimientos (TransferService.java:89, 95) y la notificación (101) se hacen antes de persistir el nuevo estado (92, 98, 104). Un fallo entre ambos pasos repite el efecto en el siguiente intento. La protección depende de que el servicio externo deduplique por `operationId`, algo que este repositorio no demuestra [TODO].
- **Estado `REVIEW` sin salida**: TransferService.java:77-79 lo asigna, pero ningún bloque de `processSteps` actúa sobre él. Las transferencias en revisión no avanzan desde el código de este repositorio.
- **Entidad JPA expuesta en la API**: TransferController.java:40, 43 y 45 devuelven `Transfer` (o una lista) directamente. Esto expone `version`, `reason` y `destinationCustomerId` (Transfer.java:22, 27, 30, 45-57).
- **Capa de servicio ligada a HTTP**: TransferService.java:14, 26, 32, 39 lanzan `ResponseStatusException`.

### 6) Evidence

- src/main/java/com/example/bank/payment/PaymentApplication.java
- src/main/java/com/example/bank/payment/api/TransferController.java
- src/main/java/com/example/bank/payment/service/TransferService.java
- src/main/java/com/example/bank/payment/client/BankingClient.java
- src/main/java/com/example/bank/payment/domain/Transfer.java
- src/main/java/com/example/bank/payment/repository/TransferRepository.java
- src/main/resources/application.properties (línea 4: `ddl-auto=update`; línea 5: `open-in-view=false`)
- Búsqueda sin resultados en `src/` y `pom.xml`: `@Transactional`, `@Async`, `@Scheduled`, `@ControllerAdvice`, `@ExceptionHandler`, `Thread`
