# Relaciones del repositorio: payment-orchestrator

> **Estado: pendiente de revisión humana. No aprobado.**
> Contrato de documento `1.0`, generado por el skill `map-repository-relationships`.
> Es entrada para un pipeline de extracción de grafo. No es un grafo importado ni prueba que la extracción o la resolución de entidades haya funcionado.

## 1. Identidad y procedencia

| Campo | Valor | Evidencia |
|---|---|---|
| Versión del contrato | `1.0` | Skill `map-repository-relationships` |
| ID del documento (provisional) | `dsanchor/kb-payment-orchestrator:docs/graph/RELATIONSHIPS.md` | Contexto del workflow |
| Tipo de fuente | `github` | Contexto del workflow |
| Propietario/repositorio | `dsanchor/kb-payment-orchestrator` | Contexto del workflow |
| URL | https://github.com/dsanchor/kb-payment-orchestrator | Contexto del workflow |
| Documento fuente | `docs/graph/RELATIONSHIPS.md` | Ruta del documento |
| Commit analizado (código) | `5a1c4d8a9844031a2d2801ad206af3cbad825ff6` | `git rev-parse HEAD`; fecha del commit 2026-12-24T11:42:38+01:00 |
| Skill `acquire-codebase-knowledge` | `0205208ddd355a41ddf4936838748f74047f08fa` | `.github/workflows/generate-codebase-knowledge.md:12` |
| Skill `map-repository-relationships` | `006318fa22ded6e9c3336798c18ad1399cc4c3f7` | `.github/workflows/generate-codebase-knowledge.md:14` |
| Fecha de extracción | 2026-12-24 | Fecha del análisis, no del commit |
| Rama de publicación | [TODO] | Se conocerá al crear la PR |
| Commit de documentación | [TODO] | Se conocerá tras el commit de la PR |
| Revisión | Pendiente. No hay aprobación humana | — |

## 2. Entidades

| Tipo | Identificador | Nombre | Tipo técnico y alias | Evidencia | Estado del identificador |
|---|---|---|---|---|---|
| `Componente` | `payment-orchestrator` | Aplicación Spring Boot payment-orchestrator | Aplicación ejecutable, puerto `8105` | `application.properties:1-2`; `src/main/java/com/example/bank/payment/PaymentApplication.java:6-8` | Canónico según configuración (`spring.application.name`) |
| `Interfaz` | `payment-orchestrator.transfers-api` | API REST de transferencias | REST/HTTP, base `/api/v1/transfers` | `src/main/java/com/example/bank/payment/api/TransferController.java:23-24` | Provisional |
| `Interfaz` | `ext.accounts-api` | Servicio de cuentas (proveedor no resuelto) | REST/HTTP, base configurable `bank.services.accounts-url` | `src/main/java/com/example/bank/payment/client/BankingClient.java:31, 37, 50`; `src/main/resources/application.properties:6` | Provisional. El prefijo `ext.` solo indica que se invoca desde este repositorio |
| `Interfaz` | `ext.risk-api` | Servicio de riesgo (proveedor no resuelto) | REST/HTTP, base configurable `bank.services.risk-url` | `BankingClient.java:32, 45`; `application.properties:7` | Provisional |
| `Interfaz` | `ext.notifications-api` | Servicio de notificaciones (proveedor no resuelto) | REST/HTTP, base configurable `bank.services.notification-url` | `BankingClient.java:33, 55`; `application.properties:8` | Provisional |
| `AlmacenDatos` | `payment-orchestrator.h2-transfers` | Base H2 en fichero con tabla `payment_transfers` | H2 embebida, fichero relativo `./data/payment-orchestrator` | `application.properties:3-4`; `src/main/java/com/example/bank/payment/domain/Transfer.java:13-14`; `pom.xml:10` | Provisional |

Los nombres `accounts`, `risk` y `notifications` proceden de las claves de configuración. No se asume que coincidan con entidades de otros repositorios. No se asserta ninguna entidad `Sistema` ni `Evento` por falta de evidencia (ver §3.2 y §4).


## 3. Relaciones

### 3.1 Respaldadas

**R-01 · `expone`**
- Origen: `Componente` `payment-orchestrator`
- Destino: `Interfaz` `payment-orchestrator.transfers-api`
- Evidencia: `src/main/java/com/example/bank/payment/api/TransferController.java:34-35` (`submit`, POST), `:42-43` (`get`, GET por id), `:44-45` (`forCustomer`, GET por `customerId`)
- Commit: `5a1c4d8a9844031a2d2801ad206af3cbad825ff6`
- Estado: respaldada

**R-02 · `invoca`**
- Origen: `Componente` `payment-orchestrator`
- Destino: `Interfaz` `ext.accounts-api`
- Evidencia: `src/main/java/com/example/bank/payment/client/BankingClient.java:31` (base URL), `:37` (`GET /api/v1/accounts/{id}`), `:50` (`POST /api/v1/accounts/{id}/movements`); `src/main/resources/application.properties:6`
- Commit: `5a1c4d8a9844031a2d2801ad206af3cbad825ff6`
- Notas: la invocación de `:50` es una escritura de movimiento. El proveedor no está resuelto (ver §4, pregunta 1).
- Estado: respaldada

**R-03 · `invoca`**
- Origen: `Componente` `payment-orchestrator`
- Destino: `Interfaz` `ext.risk-api`
- Evidencia: `BankingClient.java:32` (base URL), `:45` (`POST /api/v1/screenings`); `application.properties:7`
- Commit: `5a1c4d8a9844031a2d2801ad206af3cbad825ff6`
- Estado: respaldada

**R-04 · `invoca`**
- Origen: `Componente` `payment-orchestrator`
- Destino: `Interfaz` `ext.notifications-api`
- Evidencia: `BankingClient.java:33` (base URL), `:55` (`POST /api/v1/notifications`); `application.properties:8`
- Commit: `5a1c4d8a9844031a2d2801ad206af3cbad825ff6`
- Notas: es una llamada HTTP síncrona. No se modela como evento (ver §3.3).
- Estado: respaldada

**R-05 · `usaAlmacen`**
- Origen: `Componente` `payment-orchestrator`
- Destino: `AlmacenDatos` `payment-orchestrator.h2-transfers`
- Evidencia: `src/main/java/com/example/bank/payment/repository/TransferRepository.java:7` (`JpaRepository<Transfer, String>`); `src/main/java/com/example/bank/payment/service/TransferService.java:33` (`findById`, lectura) y `:35` (`saveAndFlush`, escritura); `Transfer.java:13-14`; `application.properties:3-4`
- Dirección: lectura y escritura (soportado por `TransferService.java:33` y `:35`)
- Commit: `5a1c4d8a9844031a2d2801ad206af3cbad825ff6`
- Estado: respaldada

### 3.2 Pendientes de revisión

**P-01 · `perteneceA` (no asertada)**
- Origen: `Componente` `payment-orchestrator`
- Destino: `Sistema` no identificado
- Evidencia parcial: `pom.xml:4` (`artifactId` `payment-orchestrator`) y `application.properties:1` (`spring.application.name`). Solo hay coincidencia de nombres; no existe declaración explícita de pertenencia a un sistema.
- Motivo de no asertar: `perteneceA` requiere evidencia explícita de pertenencia. Pendiente de confirmar (ver §4, pregunta 2).
- Commit: `5a1c4d8a9844031a2d2801ad206af3cbad825ff6`

### 3.3 Relaciones no asertadas de forma deliberada

- Llamada `llamaA` desde `payment-orchestrator` hacia los servicios de cuentas, riesgo o notificaciones: el destino no está identificado. Solo hay URLs configurables a `localhost` (`application.properties:6-8`). Se modelan como `invoca` hacia interfaz (R-02 a R-04).
- Publicación o consumo de un evento `TRANSFER_COMPLETED`: lo único que existe es un `POST` síncrono (`BankingClient.java:52-55`). El campo `eventId` (`BankingClient.java:19`) no establece un evento asíncrono.
- Colaboración interna entre `TransferController`, `TransferService`, `BankingClient` y `TransferRepository`: ocurre dentro del mismo componente y no corresponde a ningún predicado del vocabulario.

## 4. Preguntas abiertas y limitaciones

1. [ASK USER] ¿Qué servicio atiende `bank.services.accounts-url`, `bank.services.risk-url` y `bank.services.notification-url` en cada entorno? El repositorio solo define `localhost:8102`, `8103` y `8104` (`application.properties:6-8`). Sin identidad de proveedor no se asserta `llamaA`.
2. [ASK USER] ¿`payment-orchestrator` pertenece a un sistema lógico mayor? Solo hay coincidencia de nombres (P-01).
3. [ASK USER] ¿`TRANSFER_COMPLETED` es un evento asíncrono que consume otro componente, o solo la llamada HTTP síncrona de `BankingClient.java:52-55`?
4. [ASK USER] ¿Debe modelarse el pipeline `.github/workflows/publish-codebase-docs.yml` como componente? Se excluye porque es un proceso de CI, no una unidad desplegable del sistema. Publica en Azure Blob (líneas 44, 58-59, 121).
5. Limitación: el repositorio no contiene perfiles, variables de entorno ni overrides de configuración. Los destinos de las interfaces y la ruta del H2 (`./data/...`, relativa al directorio de trabajo) dependen del entorno de ejecución.
6. Limitación: no hay evidencia de que otro componente comparta la base H2 en fichero. No se asserta ningún `usaAlmacen` adicional.
7. Limitación: `TransferServiceTest.java` mockea `BankingClient` (`@MockitoBean`, línea 25). Sus tests no prueban interacciones reales con servicios externos.
8. Limitación: el clon es superficial y tiene un único commit (`5a1c4d8`). No hay historial para contrastar la evidencia.

## 5. Actualización y retirada

- Documento a reemplazar: ninguno. Es la primera versión del documento en este repositorio.
- Si cambian `application.properties` o `BankingClient.java`, hay que reevaluar R-02 a R-05.
- Retirar una entidad o relación requiere un proceso de reconciliación externo. Esta versión no elimina nodos del grafo de forma automática.
- Este documento está pendiente de revisión. Su publicación depende de que se apruebe la PR.
