# Relaciones del repositorio: payment-orchestrator

## 1. Identidad y procedencia

| Campo | Valor |
|---|---|
| Versión del contrato | `3.0` |
| ID del documento | `github:dsanchor/kb-payment-orchestrator:document:docs/graph/RELATIONSHIPS.md` |
| Tipo de fuente | `github` |
| Propietario/repositorio | `dsanchor/kb-payment-orchestrator` |
| URL | https://github.com/dsanchor/kb-payment-orchestrator |
| Documento fuente | `docs/graph/RELATIONSHIPS.md` |
| Commit analizado (código) | `0a24d34d2244e2dbf925fd985b452dcc5821001f` |
| Fecha de extracción | 2026-12-24 |

## 2. Relaciones respaldadas

### Componente de runtime

La aplicación Spring Boot `payment-orchestrator` (`github:dsanchor/kb-payment-orchestrator:component:payment-orchestrator`) es la unidad ejecutable del repositorio. Se arranca desde la clase `PaymentApplication` con `@SpringBootApplication` y `main` (`src/main/java/com/example/bank/payment/PaymentApplication.java:6-8`). Su nombre lógico es `payment-orchestrator` según `spring.application.name` (`src/main/resources/application.properties:1`) y escucha en el puerto configurado en `server.port` (`application.properties:2`).

### API de transferencias expuesta por payment-orchestrator

`payment-orchestrator` expone la interfaz REST `transfers-api` (`github:dsanchor/kb-payment-orchestrator:interface:transfers-api`), con base `/api/v1/transfers` (`src/main/java/com/example/bank/payment/api/TransferController.java:23-24`). Operaciones observadas, todas sobre HTTP:

- `POST /api/v1/transfers`, método `submit` (`TransferController.java:34-35`): crea una transferencia o, si el identificador ya existe con los mismos datos, reanuda su procesamiento (`src/main/java/com/example/bank/payment/service/TransferService.java:30-41`).
- `GET /api/v1/transfers/{id}`, método `get` (`TransferController.java:42-43`).
- `GET /api/v1/transfers?customerId=`, método `forCustomer` (`TransferController.java:44-45`).

### Interfaz de cuentas invocada por payment-orchestrator

`payment-orchestrator` invoca la interfaz REST `accounts-api` (`github:dsanchor/kb-payment-orchestrator:interface:accounts-api`) mediante un `RestClient` cuya base se toma de la clave `bank.services.accounts-url` (`src/main/java/com/example/bank/payment/client/BankingClient.java:26, 31`; `src/main/resources/application.properties:6`). Operaciones invocadas:

- `GET /api/v1/accounts/{id}`, método `account` (`BankingClient.java:36-37`): lectura de cuenta, usada para leer la cuenta origen y la destino (`TransferService.java:66-67`).
- `POST /api/v1/accounts/{id}/movements`, método `book` (`BankingClient.java:49-50`): escritura de movimientos de tipo `DEBIT` en la cuenta origen (`TransferService.java:89-90`) y de tipo `CREDIT` en la cuenta destino (`TransferService.java:95-96`).

### Interfaz de screening de riesgo invocada por payment-orchestrator

`payment-orchestrator` invoca la interfaz REST `risk-api` (`github:dsanchor/kb-payment-orchestrator:interface:risk-api`) mediante `POST /api/v1/screenings`, método `screen` (`src/main/java/com/example/bank/payment/client/BankingClient.java:43-45`). La base se toma de la clave `bank.services.risk-url` (`BankingClient.java:27, 32`; `src/main/resources/application.properties:7`). La decisión devuelta determina si la transferencia pasa a `REVIEW`, se rechaza o avanza a `PENDING_DEBIT` (`src/main/java/com/example/bank/payment/service/TransferService.java:76-85`).

### Interfaz de notificaciones invocada por payment-orchestrator

`payment-orchestrator` invoca la interfaz REST `notifications-api` (`github:dsanchor/kb-payment-orchestrator:interface:notifications-api`) mediante `POST /api/v1/notifications`, método `notifyCompleted` (`src/main/java/com/example/bank/payment/client/BankingClient.java:52-55`). La base se toma de la clave `bank.services.notification-url` (`BankingClient.java:28, 33`; `src/main/resources/application.properties:8`). La llamada se realiza cuando una transferencia está `COMPLETED` con notificación pendiente (`src/main/java/com/example/bank/payment/service/TransferService.java:100-101`).

### Almacén de transferencias usado por payment-orchestrator

`payment-orchestrator` usa el almacén `h2-payment-orchestrator` (`github:dsanchor/kb-payment-orchestrator:datastore:h2-payment-orchestrator`), una base H2 en fichero con URL `jdbc:h2:file:./data/payment-orchestrator` (`src/main/resources/application.properties:3`). Persiste la entidad `Transfer` en la tabla `payment_transfers` (`src/main/java/com/example/bank/payment/domain/Transfer.java:14`) a través de `TransferRepository` (`src/main/java/com/example/bank/payment/repository/TransferRepository.java:7`). Dirección del acceso:

- Lectura: búsqueda por identificador (`src/main/java/com/example/bank/payment/service/TransferService.java:26, 33`) y consulta por cliente (`TransferService.java:28`; `TransferRepository.java:8`).
- Escritura: inserción de transferencias nuevas y persistencia de cada cambio de estado mediante `saveAndFlush` (`TransferService.java:35, 55, 60, 73, 79, 83, 86, 92, 98, 104`).

El driver H2 es una dependencia de runtime (`pom.xml:10`).

