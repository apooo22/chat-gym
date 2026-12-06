# Implementation Plan: Mensajería entre Socios y Personal del Gimnasio

**Branch**: `001-mensajeria-tiempo-real` | **Date**: 2026-12-05 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/001-mensajeria-tiempo-real/spec.md`, más
`docs/prompts/features/04-plan.md` (decisiones técnicas propuestas) y la constitución v1.0.0.

**Note**: This template is filled in by the `/speckit-plan` command; its definition describes the execution workflow.

## Summary

GymChat Feature 001 ofrece mensajería entre socios y personal: conversaciones privadas
(`MEMBER` ↔ `TRAINER`/`STAFF`), grupos (clase, programa, reto, evento) con sincronización
automática de inscripciones, canal único de anuncios, estados de lectura, presencia, adjuntos
(JPG/PNG ≤ 5 MB, PDF ≤ 10 MB), estados de conversación, moderación, bloqueos, auditoría y
supresión de datos.

Enfoque técnico: monolito modular Spring Boot 4 / Java 25 con arquitectura hexagonal en módulos
Maven. REST (OpenAPI 3.1) para consultas y gestión; WebSocket + STOMP (AsyncAPI 3.0) con broker
en memoria y colas por usuario para el envío y los eventos en tiempo real; PostgreSQL 16 con
Flyway. Orden de mensajes y paginación por `seq` por conversación; lectura con marcas por
participante. Ver [research.md](research.md).

## Technical Context

**Language/Version**: Java 25 (LTS), `maven.compiler.release=25`; records, sealed interfaces,
pattern matching y virtual threads.

**Primary Dependencies**: Spring Boot 4.0.x (Spring Framework 7): Web MVC, WebSocket/STOMP,
Security (OAuth2 Resource Server, JWT), Data JPA, Validation, Actuator; Flyway; MapStruct;
Micrometer + Micrometer Tracing (OpenTelemetry). Build: `openapi-generator-maven-plugin`,
`maven-enforcer-plugin`, `spotless-maven-plugin`, `maven-checkstyle-plugin`,
`jacoco-maven-plugin`, `pitest-maven`, `dependency-check-maven`.

**Storage**: PostgreSQL 16 (incluidos los bytes de adjuntos en `bytea`, R-10). Esquema solo por
Flyway; `spring.jpa.hibernate.ddl-auto=validate`.

**Testing**: JUnit Jupiter, AssertJ, Mockito, ArchUnit, Testcontainers (PostgreSQL 16),
`spring-security-test`, `json-schema-validator` (contratos STOMP), Surefire (`*Test`) y Failsafe
(`*IT`). Prohibido H2.

**Target Platform**: Linux en contenedor (JRE 25), detrás de TLS. Clientes web y móviles fuera
del alcance de esta feature.

**Project Type**: Servicio web (backend) — monolito modular multi-módulo Maven.

**Performance Goals**: entrega de mensajes p95 < 300 ms (SC-002); 1.000 conexiones WebSocket
por instancia (SC-003); primera página de historial < 1 s (SC-004); presencia < 5 s (SC-009).

**Constraints**: paginación solo por cursor; sin brokers, cachés ni almacenamiento de objetos
externos (Principio VIII); nunca registrar contenido de mensajes ni datos personales; Ley 1581
de 2012.

**Scale/Scope**: un gimnasio — del orden de miles de usuarios, una instancia; 28 requisitos
funcionales, 7 historias de usuario, ~45 operaciones REST/STOMP.

No quedan `NEEDS CLARIFICATION` técnicos: todos se resolvieron en [research.md](research.md).

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principio | Cumplimiento en este plan | Estado |
|---|---|---|
| I. API-First | OpenAPI 3.1 y AsyncAPI 3.0 escritos en Fase 1 ([contracts/](contracts/)), antes del código; se mueven a `gymchat-contracts/src/main/resources/api`. DTOs e interfaces generados (`interfaceOnly`, `useJakartaEe`, `useBeanValidation`); payloads STOMP con esquema único (R-02). Errores RFC 9457 (R-18). Spectral: **0 errores** en ambos contratos (41 avisos de estilo, a corregir al mover los contratos). | ✅ |
| II. Test-First | Orden contrato → integración → dominio → implementación; Surefire/Failsafe; Testcontainers con PostgreSQL 16; JaCoCo ≥ 90 % domain/application y ≥ 80 % global; PIT ≥ 75 % en domain. Cada tarea de `tasks.md` empezará por su test en rojo. | ✅ |
| III. Hexagonal | Módulos y dependencias según la constitución; domain y application sin Spring/JPA/Jackson (Enforcer `bannedDependencies` + ArchUnit); entidades JPA separadas con MapStruct; ningún adaptador depende de otro. `gymchat-adapter-out-notification` no se crea en esta feature (R-16). | ✅ |
| IV. Stack y Maven | Java 25, Boot 4.x, PostgreSQL 16, Flyway, `mvnw` versionado, BOM en el padre, versiones centralizadas, Enforcer, Spotless, Checkstyle, `./mvnw clean verify`, perfiles `-Pmutation`, `-Psecurity`, `-Pdocker`. Dependencias nuevas justificadas abajo. | ✅ |
| V. Docker | Dockerfile multi-stage (R-21), no-root, healthcheck Actuator, capas; compose con app + PostgreSQL; configuración por entorno; misma imagen entre entornos (adjuntos en PostgreSQL, no en disco local). | ✅ con 1 justificación (Keycloak de desarrollo) |
| VI. Seguridad | OAuth2/OIDC JWT; autorización por rol y por pertenencia en cada caso de uso; JWT en el handshake STOMP; colas por usuario (R-03); Ley 1581 (supresión R-15); validación, sanitización (R-19) y rate limiting (R-13); Dependency-Check CVSS ≥ 7 y Trivy. | ✅ |
| VII. Observabilidad | Logs JSON con `correlation-id`, sin contenido ni datos personales; Micrometer, OpenTelemetry, Actuator; métricas de latencia para p95; cursor en lugar de offset. | ✅ |
| VIII. Simplicidad | Un artefacto (`gymchat-bootstrap`); broker en memoria, adjuntos en PostgreSQL, rate limiting y detección de tipos sin librerías; sin tablas `message_reads`/`announcements` (R-08, R-09). | ✅ |

**Re-evaluación tras la Fase 1**: el diseño (data-model, contratos, quickstart) no introduce
violaciones nuevas. Gate superado.

### Dependencias nuevas (justificación exigida por el Principio IV)

| Dependencia | Scope | Justificación |
|---|---|---|
| `com.networknt:json-schema-validator` | test | Validar los payloads STOMP contra el contrato (R-02); no hay generador AsyncAPI para Java. |
| `org.springframework.security:spring-security-test` | test | JWT simulados por rol en tests de REST y STOMP sin un IdP. |
| `org.mapstruct:mapstruct` (+ processor) | compile/annotation processor | Exigido por la constitución (entidades JPA ≠ dominio). |
| `com.tngtech.archunit:archunit-junit5` | test | Exigido por la constitución. |
| `org.testcontainers:postgresql` / `junit-jupiter` | test | Exigido por la constitución (PostgreSQL real). |

## Project Structure

### Documentation (this feature)

```text
specs/001-mensajeria-tiempo-real/
├── plan.md              # Este archivo
├── research.md          # Fase 0: decisiones R-01…R-23
├── data-model.md        # Fase 1: dominio, casos de uso, tablas
├── quickstart.md        # Fase 1: guía de validación de punta a punta
├── contracts/
│   ├── gymchat-api.yaml       # OpenAPI 3.1 (REST + esquemas de tiempo real)
│   └── gymchat-realtime.yaml  # AsyncAPI 3.0 (STOMP)
├── checklists/
│   ├── requirements.md
│   └── feature-001.md
└── tasks.md             # Fase 2 (/speckit-tasks; no lo crea /speckit-plan)
```

### Source Code (raíz del repositorio `chat-gym/`)

Paquete raíz `com.gymchat`.

```text
pom.xml                                   # gymchat-parent (packaging=pom): BOM, versiones, plugins, perfiles
mvnw, mvnw.cmd, .mvn/wrapper/
.spectral.yaml                            # spectral:oas + spectral:asyncapi
Dockerfile
compose.yaml                              # app + postgres; perfil "auth" con Keycloak de desarrollo
docker/keycloak/gymchat-realm.json

gymchat-contracts/
└── src/main/resources/api/
    ├── gymchat-api.yaml
    └── gymchat-realtime.yaml             # código generado en target/generated-sources (no versionado)

gymchat-domain/                           # Java puro
└── src/
    ├── main/java/com/gymchat/domain/
    │   ├── conversation/                 # Conversation, Participant, ConversationState, PairPolicy…
    │   ├── message/                      # Message, MessageContent, Sequence, AttachmentSpec…
    │   ├── moderation/                   # Report, UserBlock, ModerationAction
    │   ├── user/                         # UserId, Role, Actor
    │   └── event/                        # eventos de dominio (sealed interface DomainEvent)
    └── test/java/com/gymchat/domain/     # *Test

gymchat-application/                      # casos de uso y puertos (Java puro)
└── src/
    ├── main/java/com/gymchat/application/
    │   ├── port/in/                      # un puerto por caso de uso (data-model §4)
    │   ├── port/out/                     # ConversationRepository, MessageRepository, AttachmentStore,
    │   │                                 # UserDirectory, AuditLog, EventPublisher, PresenceRegistry, ClockPort
    │   ├── service/                      # implementación de los casos de uso
    │   └── ratelimit/                    # token bucket (R-13)
    └── test/java/com/gymchat/application/

gymchat-adapter-in-rest/                  # implementa interfaces generadas; Problem Details
└── src/
    ├── main/java/com/gymchat/adapter/in/rest/
    └── test/java/…                       # *Test (MockMvc) y *IT de contrato contra el OpenAPI

gymchat-adapter-in-websocket/             # STOMP: CONNECT con JWT, comandos /app, colas /user
└── src/
    ├── main/java/com/gymchat/adapter/in/websocket/
    └── test/java/…                       # *IT con cliente STOMP + validación de esquemas

gymchat-adapter-out-persistence/          # JPA, MapStruct, Flyway
└── src/
    ├── main/java/com/gymchat/adapter/out/persistence/
    ├── main/resources/db/migration/      # V1__baseline.sql, …
    └── test/java/…                       # *IT con Testcontainers PostgreSQL 16

gymchat-bootstrap/                        # @SpringBootApplication, seguridad, wiring, scheduling
└── src/
    ├── main/java/com/gymchat/bootstrap/
    ├── main/resources/application.yaml
    └── test/java/…                       # ArchUnit, *IT de punta a punta
```

**Structure Decision**: estructura multi-módulo de la constitución (Principio III). Se omite
`gymchat-adapter-out-notification` en esta feature (R-16). El broker STOMP en memoria vive en
`gymchat-adapter-in-websocket`; la distribución de eventos la hace un adaptador del puerto
`EventPublisher` ubicado en ese mismo módulo, para que ningún adaptador dependa de otro.

## Spec follow-ups (no bloquean el plan)

El plan implementa la spec tal como está. Estos puntos de negocio siguen abiertos (checklist
[feature-001.md](checklists/feature-001.md)) y conviene cerrarlos antes de `/speckit-tasks`:

1. **CHK027/CHK028**: el archivado por 90 días sin mensajes afectaría al canal de avisos y a los
   grupos de clase en curso; tampoco está definido qué pasa con una inscripción en un grupo
   archivado o cerrado. La exclusión queda preparada como configuración (R-12).
2. **CHK029**: la supresión por Habeas Data es la única excepción a la inmutabilidad; R-15
   propone cómo, pero la spec debería decirlo.
3. **CHK049**: los límites contra el abuso (30 mensajes/min, 20 adjuntos/h, 10 reportes/h) son
   valores técnicos por defecto (R-13); negocio puede ajustarlos.
4. **Reportes**: la spec dice "pendiente de revisión"; el plan añade `PENDING → REVIEWED` con
   resolución `HIDDEN`/`NO_ACTION` (data-model §2).

## Complexity Tracking

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| `compose.yaml` incluye Keycloak (solo con `--profile auth`) además de app + PostgreSQL (Principio V) | El quickstart necesita tokens OIDC reales con los 4 roles y un cliente de integración. | Firmar JWT con un script propio es frágil y no prueba la validación real del emisor; sin el perfil, `docker compose up` sigue levantando solo app + PostgreSQL. |
