# Relaciones del repositorio: payment-orchestrator

## 1. Identidad y procedencia

| Campo | Valor |
|---|---|
| Versión del contrato | `2.0` |
| ID del documento | `github:dsanchor/kb-payment-orchestrator:document:docs/graph/RELATIONSHIPS.md` |
| Tipo de fuente | `github` |
| Propietario/repositorio | `dsanchor/kb-payment-orchestrator` |
| URL | https://github.com/dsanchor/kb-payment-orchestrator |
| Documento fuente | `docs/graph/RELATIONSHIPS.md` |
| Commit analizado (código) | `ff081ae9d387d9791783fa4cf320557007eed6f3` |
| Fecha de extracción | 2026-12-24 |

## 2. Relaciones respaldadas

### R-01 · `expone`

- Origen: `Componente` `github:dsanchor/kb-payment-orchestrator:Componente:payment-orchestrator` (aplicación Spring Boot `payment-orchestrator`)
- Destino: `Interfaz` `github:dsanchor/kb-payment-orchestrator:Interfaz:transfers-api` (API REST de transferencias, base `/api/v1/transfers`)
- Evidencia: `src/main/java/com/example/bank/payment/api/TransferController.java:23-24` (`@RestController`, `@RequestMapping`), `:34-35` (`submit`, `POST /api/v1/transfers`), `:42-43` (`get`, `GET /api/v1/transfers/{id}`), `:44-45` (`forCustomer`, `GET /api/v1/transfers?customerId=`)
- Protocolo observado: HTTP
- Repositorio: `dsanchor/kb-payment-orchestrator`
- Commit analizado: `ff081ae9d387d9791783fa4cf320557007eed6f3`

### R-02 · `invoca`

- Origen: `Componente` `github:dsanchor/kb-payment-orchestrator:Componente:payment-orchestrator` (aplicación Spring Boot `payment-orchestrator`)
- Destino: `Interfaz` `github:dsanchor/kb-payment-orchestrator:Interfaz:accounts-api` (API REST de cuentas, base configurada con `bank.services.accounts-url`)
- Evidencia: `src/main/java/com/example/bank/payment/client/BankingClient.java:26` (inyección de `bank.services.accounts-url`), `:31` (cliente REST con esa base), `:37` (`GET /api/v1/accounts/{id}`), `:50` (`POST /api/v1/accounts/{id}/movements`); `src/main/resources/application.properties:6`
- Protocolo observado: HTTP (`RestClient`)
- Repositorio: `dsanchor/kb-payment-orchestrator`
- Commit analizado: `ff081ae9d387d9791783fa4cf320557007eed6f3`

### R-03 · `invoca`

- Origen: `Componente` `github:dsanchor/kb-payment-orchestrator:Componente:payment-orchestrator` (aplicación Spring Boot `payment-orchestrator`)
- Destino: `Interfaz` `github:dsanchor/kb-payment-orchestrator:Interfaz:risk-api` (API REST de screenings, base configurada con `bank.services.risk-url`)
- Evidencia: `src/main/java/com/example/bank/payment/client/BankingClient.java:27` (inyección de `bank.services.risk-url`), `:32` (cliente REST con esa base), `:45` (`POST /api/v1/screenings`); `src/main/resources/application.properties:7`
- Protocolo observado: HTTP (`RestClient`)
- Repositorio: `dsanchor/kb-payment-orchestrator`
- Commit analizado: `ff081ae9d387d9791783fa4cf320557007eed6f3`

### R-04 · `invoca`

- Origen: `Componente` `github:dsanchor/kb-payment-orchestrator:Componente:payment-orchestrator` (aplicación Spring Boot `payment-orchestrator`)
- Destino: `Interfaz` `github:dsanchor/kb-payment-orchestrator:Interfaz:notifications-api` (API REST de notificaciones, base configurada con `bank.services.notification-url`)
- Evidencia: `src/main/java/com/example/bank/payment/client/BankingClient.java:28` (inyección de `bank.services.notification-url`), `:33` (cliente REST con esa base), `:55` (`POST /api/v1/notifications`); `src/main/resources/application.properties:8`
- Protocolo observado: HTTP (`RestClient`)
- Repositorio: `dsanchor/kb-payment-orchestrator`
- Commit analizado: `ff081ae9d387d9791783fa4cf320557007eed6f3`

### R-05 · `usaAlmacen`

- Origen: `Componente` `github:dsanchor/kb-payment-orchestrator:Componente:payment-orchestrator` (aplicación Spring Boot `payment-orchestrator`)
- Destino: `AlmacenDatos` `github:dsanchor/kb-payment-orchestrator:AlmacenDatos:h2-payment-orchestrator` (base H2 en fichero `./data/payment-orchestrator`, tabla `payment_transfers`)
- Evidencia: `src/main/resources/application.properties:3-4` (datasource H2 en fichero); `src/main/java/com/example/bank/payment/domain/Transfer.java:14` (`@Table(name = "payment_transfers")`); `src/main/java/com/example/bank/payment/repository/TransferRepository.java:7` (`JpaRepository<Transfer, String>`); `src/main/java/com/example/bank/payment/service/TransferService.java:33` (`findById`, lectura) y `:35` (`saveAndFlush`, escritura); `pom.xml:10` (dependencia `h2`)
- Dirección: lectura y escritura
- Repositorio: `dsanchor/kb-payment-orchestrator`
- Commit analizado: `ff081ae9d387d9791783fa4cf320557007eed6f3`

