# Technology Stack

> Código analizado: `4f050173d8d7c6a49fa7134f61cccfcb301f7b01` · Skill: `acquire-codebase-knowledge@0205208ddd355a41ddf4936838748f74047f08fa`

## Core Sections (Required)

### 1) Runtime Summary

| Area | Value | Evidence |
|------|-------|----------|
| Primary language | Java (`java.version` = 17) | pom.xml:5 |
| Runtime + version | JDK 17 declarado. Versión real de ejecución: [TODO] (no hay Dockerfile ni `.java-version`) | pom.xml:5 |
| Package manager | Maven. No hay wrapper `mvnw` en la raíz | pom.xml; raíz del repositorio |
| Module/build system | Maven con `spring-boot-starter-parent` 3.4.3 y `spring-boot-maven-plugin` | pom.xml:3, pom.xml:13 |

### 2) Production Frameworks and Dependencies

Las versiones las gestiona el parent `spring-boot-starter-parent` 3.4.3 (pom.xml:3). El pom no fija versiones explícitas.

| Dependency | Version | Role in system | Evidence |
|------------|---------|----------------|----------|
| spring-boot-starter-web | 3.4.3 (gestionada) | API REST (`@RestController`) y cliente HTTP (`RestClient`) | pom.xml:7 |
| spring-boot-starter-data-jpa | 3.4.3 (gestionada) | Persistencia JPA (`JpaRepository`, entidad `Transfer`) | pom.xml:8 |
| spring-boot-starter-validation | 3.4.3 (gestionada) | Bean Validation sobre el DTO de entrada | pom.xml:9 |
| com.h2database:h2 | Gestionada por Boot 3.4.3 (versión exacta: [TODO]) | Base de datos embebida en fichero. Scope `runtime`, así que está presente en ejecución | pom.xml:10 |

### 3) Development Toolchain

| Tool | Purpose | Evidence |
|------|---------|----------|
| spring-boot-starter-test | JUnit 5, AssertJ, Mockito y soporte de `@SpringBootTest` / `@MockitoBean` | pom.xml:11; src/test/java/com/example/bank/payment/TransferServiceTest.java:3-20 |
| spring-boot-maven-plugin | Empaquetado ejecutable y `spring-boot:run` | pom.xml:13 |
| Maven lifecycle | Compilación y tests (`mvn test`). No hay plugins de test configurados | pom.xml (sin bloque de plugins adicional) |
| Lint / formato | No configurado. No hay ficheros de configuración de linter en la raíz | Scan: "LINTING AND FORMATTING CONFIG" |
| Cobertura | No configurada. No hay JaCoCo en pom.xml | pom.xml |

### 4) Key Commands

Comandos derivados de pom.xml. No se ejecutaron en esta sesión (Maven no está en la lista de comandos permitidos).

```bash
mvn -B -DskipTests package   # compilar y empaquetar (JDK 17 + Maven)
mvn test                     # ejecutar tests
mvn spring-boot:run          # arrancar la aplicación (puerto 8105)
# Lint / formato: [TODO] no configurado
# Cobertura: [TODO] no configurada
```

### 5) Environment and Config

- Config sources: `src/main/resources/application.properties` (líneas 1-8).
- Required env vars: ninguna declarada. No hay lecturas de variables de entorno en `src/` (búsqueda `getenv` sin resultados). Las URLs de servicios usan las claves `bank.services.*` (application.properties:6-8). Mecanismo de sobrescritura en despliegue: [TODO].
- Deployment/runtime constraints: puerto 8105 (application.properties:2); base H2 en fichero relativo `./data/payment-orchestrator` (application.properties:3); `spring.jpa.hibernate.ddl-auto=update` (application.properties:4).

### 6) Evidence

- pom.xml
- src/main/resources/application.properties
- src/test/java/com/example/bank/payment/TransferServiceTest.java
- Scan: secciones "STACK DETECTION", "LINTING AND FORMATTING CONFIG", "ENVIRONMENT VARIABLE TEMPLATES"
