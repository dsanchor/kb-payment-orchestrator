# Codebase Concerns

> Código analizado: `0a24d34d2244e2dbf925fd985b452dcc5821001f` · Skill: `acquire-codebase-knowledge@0205208ddd355a41ddf4936838748f74047f08fa`

## Core Sections (Required)

### 1) Top Risks (Prioritized)

| Severity | Concern | Evidence | Impact | Suggested action |
|----------|---------|----------|--------|------------------|
| high | Sin autenticación ni autorización en la API. Cualquiera puede leer una transferencia por ID o listar las de un `customerId` | TransferController.java:42-45; pom.xml:7-11 (sin Spring Security) | Exposición de datos entre clientes | Definir el modelo de identidad [ASK USER]; comprobar la propiedad de la transferencia |
| high | Idempotencia de movimientos delegada al servicio accounts. El `operationId` es determinista, pero el código no lo guarda antes de la llamada | TransferService.java:89-92, 95-98 | Un fallo entre el `book` y el `saveAndFlush` repite el débito o el abono | Confirmar la deduplicación por `operationId` en el servicio externo [TODO]; registrar el intento antes del movimiento |
| med | Bloqueo global `synchronized` con E/S dentro del método | TransferService.java:30; BankingClient.java:29-30 | Throughput limitado a una transferencia a la vez por instancia; latencia acumulada | Usar bloqueo por transferencia o confiar en BD (`@Version`) y quitar `synchronized` [ASK USER] |
| med | Varias instancias no están soportadas de forma explícita. `@Version` existe pero la excepción de bloqueo optimista no se maneja | Transfer.java:30; TransferService.java:35 (sin captura de excepciones de concurrencia) | Errores 500 bajo concurrencia; el `synchronized` no protege entre instancias | Confirmar el número de instancias [ASK USER]; añadir manejo de excepciones de concurrencia |
| med | `REVIEW` es un estado terminal en el código | TransferService.java:77-79 (sin transiciones desde `REVIEW`) | Las transferencias revisadas no se pueden resolver desde la API | Definir el proceso de revisión [ASK USER] |
| med | La entidad JPA se devuelve directamente en la API | TransferController.java:40, 43, 45; Transfer.java:45-57 | Acoplamiento del contrato a la persistencia; exposición de `version`, `reason`, `destinationCustomerId` | Introducir un DTO de respuesta |
| med | Consulta sin paginación y sin índice declarado | TransferController.java:44-45; TransferRepository.java:8; Transfer.java:14-19 | Respuestas grandes y consultas lentas al crecer | Paginar y declarar índice sobre `customerId` |
| med | Esquema con `ddl-auto=update` sobre H2 en fichero, sin migraciones | application.properties:3-4 | Deriva de esquema; datos en un único fichero local | Confirmar si H2 es el almacenamiento previsto fuera de desarrollo [ASK USER]; introducir migraciones |
| low | Sin manejador global de errores. Las excepciones no mapeadas llegan como respuesta por defecto de Spring | Búsqueda `@ControllerAdvice` / `@ExceptionHandler` sin resultados en `src/` | Respuestas inconsistentes | Añadir `@ControllerAdvice` si se necesita un formato de error fijo |
| low | Logs con `ex.getMessage()` del upstream sin redacción | TransferService.java:58 | Posible filtrado de detalles internos en logs | Revisar qué contiene el mensaje [TODO] |
| low | Las URL de los servicios apuntan a `localhost` por HTTP, sin perfiles | application.properties:6-8 | Configuración no preparada para despliegue | Documentar la sobrescritura por entorno [ASK USER] |
| low | No hay `.gitignore`. `data/` (H2) y `target/` (Maven) no están excluidos | Ausencia de `.gitignore` en la raíz; application.properties:3 | Riesgo de subir datos o artefactos | Añadir `.gitignore` |
| low | Sin ejecución de tests en CI | `.github/workflows/` contiene `generate-codebase-knowledge.md` (y su `.lock.yml`) y `publish-codebase-docs.yml`; ninguno ejecuta `mvn test` | Regresiones sin detectar | Añadir un workflow con `mvn test` [ASK USER] |

### 2) Technical Debt

| Debt item | Why it exists | Where | Risk if ignored | Suggested fix |
|-----------|---------------|-------|-----------------|---------------|
| `synchronized` global en `submit` | Garantizar la coherencia dentro de una instancia | TransferService.java:30 | Cuello de botella y falsa sensación de seguridad entre instancias | Bloqueo por ID o control en BD |
| `processSteps` como una sola máquina de estados con llamadas externas en medio | Simplicidad inicial | TransferService.java:64-107 | Cambios difíciles de razonar | Pruebas por transición antes de cambiar el flujo |
| Setter `setDestinationCustomerId` fuera del patrón de transiciones | Asignación directa del dato | Transfer.java:43 | Mutación del estado sin `updatedAt` | Hacer el campo parte de `transition` o de un método de dominio |
| Lógica de error duplicada en `process` | Dos ramas `catch` casi iguales | TransferService.java:47-60 | Divergencia al cambiar un caso | Extraer un método común |
| Servicio con `ResponseStatusException` | Atajo para devolver códigos HTTP | TransferService.java:14, 26, 32, 39 | Capa de servicio acoplada a HTTP | Excepciones de dominio y traducción en el controlador |

### 3) Security Concerns

| Risk | OWASP category (if applicable) | Evidence | Current mitigation | Gap |
|------|--------------------------------|----------|--------------------|-----|
| Lectura de cualquier transferencia por ID (IDOR) | A01 Broken Access Control | TransferController.java:42-43; TransferService.java:25-27 | Ninguna | Sin comprobación de identidad ni de propiedad |
| Listado por `customerId` sin autenticación | A01 Broken Access Control | TransferController.java:44-45; TransferService.java:28 | Ninguna | `customerId` lo aporta el propio cliente como parámetro |
| Enumeración de IDs de transferencia | A04 Insecure Design | TransferService.java:33-39 (`CONFLICT` "Transfer ID already used") | Límite de caracteres del ID (TransferController.java:26-29) | La respuesta confirma la existencia de un ID ajeno |
| Movimientos sin autenticación hacia servicios externos | A07 Identification and Authentication Failures | BankingClient.java:36-55 (sin cabeceras de auth) | Ninguna en el código | Confirmar el modelo de auth de los servicios [ASK USER] |
| HTTP sin TLS en las URL de servicios | A02 Cryptographic Failures | application.properties:6-8 | Ninguna | Usar HTTPS en despliegue [ASK USER] |
| Logs con detalle de upstream | A09 Security Logging and Monitoring Failures | TransferService.java:49, 58 | Logs solo con IDs y estados | Revisar el contenido de `ex.getMessage()` |
| Entrada validada en el cuerpo de `POST` | A03 Injection | TransferController.java:26-31 (`@Pattern`, `@DecimalMin`, `@Digits`); TransferRepository.java:8 (consulta derivada) | Validación de tipos y formatos en el DTO; consultas parametrizadas por Spring Data | Los parámetros de `GET` no tienen validación de formato: `id` (TransferController.java:43) y `customerId` (TransferController.java:45) |

### 4) Performance and Scaling Concerns

| Concern | Evidence | Current symptom | Scaling risk | Suggested improvement |
|---------|----------|-----------------|-------------|-----------------------|
| Peticiones serializadas por instancia | TransferService.java:30 | Las transferencias esperan a que termine la anterior | Escala mal con más carga | Bloqueo por transferencia |
| Dos consultas de cuenta secuenciales | TransferService.java:66-67 | Latencia de dos llamadas en serie | Latencia creciente con la red | Paralelizar las lecturas (no afecta a los movimientos, que deben ser secuenciales: 89, 95) |
| Listado sin límite | TransferController.java:44-45; TransferRepository.java:8 | Respuesta que crece con el número de transferencias | Memoria y tiempo | Paginación |
| Sin índice declarado sobre `customerId` | Transfer.java:14-19 | Consulta por cliente depende del esquema real [TODO] | Consultas lentas | Índice explícito |
| H2 en fichero | application.properties:3 | Un único proceso escribe en el fichero | No escala horizontalmente | Base de datos de servidor [ASK USER] |
| N+1 queries | No hay relaciones JPA en `Transfer` (Transfer.java:13-30) | Sin síntomas observados | Ninguno con el modelo actual | N/A |

### 5) Fragile/High-Churn Areas

| Area | Why fragile | Churn signal | Safe change strategy |
|------|-------------|-------------|----------------------|
| `TransferService.processSteps` (TransferService.java:64-107) | Máquina de estados con efectos externos y persistencia intermedia | Scan: el clon es superficial (1 commit, `0a24d34`); no hay historial para medir churn. [TODO: historial completo] | Añadir tests por transición antes de tocar el flujo; no cambiar los `operationId` ni los estados existentes |
| `BankingClient` (BankingClient.java:15-19) | Los records reflejan el contrato JSON de los servicios externos | Sin datos de churn | Cambiar un record solo junto con el contrato del servicio externo |

### 6) `[ASK USER]` Questions

1. [ASK USER] ¿Los endpoints de transferencias deben exigir autenticación y comprobar que la transferencia pertenece al cliente que la consulta?
2. [ASK USER] ¿El servicio accounts deduplica movimientos por `operationId` (`<id>-debit`, `<id>-credit`)? ¿Y el servicio notifications por `eventId`?
3. [ASK USER] ¿Está previsto ejecutar varias instancias? Si es así, ¿bastan `synchronized` y `@Version` o hace falta bloqueo en base de datos?
4. [ASK USER] ¿Cómo debe resolverse una transferencia en `REVIEW` y a qué estado debe pasar?
5. [ASK USER] ¿H2 en fichero con `ddl-auto=update` es el almacenamiento previsto también fuera de desarrollo? ¿Hay migraciones previstas?
6. [ASK USER] ¿Qué URL y qué autenticación usa cada servicio externo en cada entorno? Hoy solo hay `localhost` y HTTP sin auth.
7. [ASK USER] ¿El listado por cliente debe ser paginado?
8. [ASK USER] ¿Se espera un workflow de CI que ejecute `mvn test`?
9. [ASK USER] ¿Qué versión de JDK y de Maven se usa en despliegue?

### 7) Evidence

- Scan: "TODO / FIXME / HACK" (0 en `src/`; las coincidencias del scan son de `.github/skills/.../scan.py`, que es tooling y no código de producción)
- Scan: "HIGH-CHURN FILES" y "GIT RECENT COMMITS" (clon superficial, 1 commit visible)
- src/main/java/com/example/bank/payment/service/TransferService.java
- src/main/java/com/example/bank/payment/api/TransferController.java
- src/main/java/com/example/bank/payment/client/BankingClient.java
- src/main/java/com/example/bank/payment/domain/Transfer.java
- src/main/resources/application.properties
- pom.xml
