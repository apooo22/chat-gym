---

description: "Task list for Feature 001: Mensajería entre Socios y Personal del Gimnasio"
---

# Tasks: Mensajería entre Socios y Personal del Gimnasio

**Input**: Design documents from `specs/001-mensajeria-tiempo-real/` (también
`docs/prompts/features/05-tasks.md`)

**Prerequisites**: [plan.md](plan.md), [spec.md](spec.md), [research.md](research.md),
[data-model.md](data-model.md), [contracts/](contracts/), [quickstart.md](quickstart.md)

**Tests**: obligatorios (Constitución, Principio II — TDD). En cada historia, las tareas de test
van primero y DEBEN fallar (Red) antes de implementar. Unitarios `*Test` (Surefire); integración y
contrato `*IT` (Failsafe, Testcontainers PostgreSQL 16).

**Organization**: por historia de usuario de [spec.md](spec.md) (US1–US7). Correspondencia con
las fases de `05-tasks.md`: "US1 Mensajería Privada" = US1 + US2; "US2 Historial" = US3;
"US3 Lectura y Presencia" = US3 (lectura) + US6; "US4 Grupos y Anuncios" = US4 + US5 (+ moderación
en US7). Las capacidades que `05-tasks.md` no recogía (adjuntos, estados de conversación,
bloqueos, reportes, supresión, sincronización de inscripciones) están en sus historias.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- Include exact file paths in descriptions

## Path Conventions

Rutas relativas a `chat-gym/` (raíz del proyecto Maven, ver [plan.md](plan.md)). Abreviaturas de
paquete usadas en las rutas:

- `domain/…` = `gymchat-domain/src/main/java/com/gymchat/domain/…` (tests en `gymchat-domain/src/test/java/com/gymchat/domain/…`)
- `application/…` = `gymchat-application/src/main/java/com/gymchat/application/…` (tests en `gymchat-application/src/test/java/com/gymchat/application/…`)
- `rest/…` = `gymchat-adapter-in-rest/src/main/java/com/gymchat/adapter/in/rest/…` (tests en `gymchat-adapter-in-rest/src/test/java/com/gymchat/adapter/in/rest/…`)
- `ws/…` = `gymchat-adapter-in-websocket/src/main/java/com/gymchat/adapter/in/websocket/…` (tests en `gymchat-adapter-in-websocket/src/test/java/com/gymchat/adapter/in/websocket/…`)
- `persistence/…` = `gymchat-adapter-out-persistence/src/main/java/com/gymchat/adapter/out/persistence/…` (tests en `gymchat-adapter-out-persistence/src/test/java/com/gymchat/adapter/out/persistence/…`)
- `migration/…` = `gymchat-adapter-out-persistence/src/main/resources/db/migration/…`
- `bootstrap/…` = `gymchat-bootstrap/src/main/java/com/gymchat/bootstrap/…` (tests en `gymchat-bootstrap/src/test/java/com/gymchat/bootstrap/…`)

Las migraciones tienen versión fija por fase para evitar choques al trabajar en paralelo.

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: proyecto Maven multi-módulo, contratos y puertas de calidad (Principios I, III, IV).

- [X] T001 Crear `pom.xml` padre `gymchat-parent` (packaging=pom) con los módulos `gymchat-contracts`, `gymchat-domain`, `gymchat-application`, `gymchat-adapter-in-rest`, `gymchat-adapter-in-websocket`, `gymchat-adapter-out-persistence`, `gymchat-bootstrap` y un `pom.xml` mínimo en cada módulo con las dependencias entre módulos del [plan.md](plan.md) (sin `gymchat-adapter-out-notification`, R-16)
- [X] T002 Generar Maven Wrapper (`mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`) con Maven 3.9.x y versionarlo
- [X] T003 Configurar en `pom.xml` padre: `maven.compiler.release=25`, import del BOM `spring-boot-dependencies` 4.0.x en `<dependencyManagement>`, todas las versiones en `<properties>`/`<dependencyManagement>`/`<pluginManagement>` (R-01) y las dependencias de test justificadas en [plan.md](plan.md)
- [X] T004 Configurar `maven-enforcer-plugin` en `pom.xml` padre: `requireJavaVersion [25,)`, `requireMavenVersion [3.9,)`, `dependencyConvergence`, `banDuplicatePomDependencyVersions`, `requireReleaseDeps` (perfil release) y `bannedDependencies` (`org.springframework*`, `jakarta.persistence*`, `com.fasterxml.jackson*`) aplicado en `gymchat-domain/pom.xml` y `gymchat-application/pom.xml`
- [X] T005 [P] Configurar `spotless-maven-plugin` (formato Java y POM, check en `verify`) en `pom.xml` padre
- [X] T006 [P] Configurar `maven-checkstyle-plugin` con `config/checkstyle/checkstyle.xml` (falla el build) en `pom.xml` padre
- [X] T007 [P] Configurar `maven-surefire-plugin` (`*Test`) y `maven-failsafe-plugin` (`*IT`, `integration-test`/`verify`) en `pom.xml` padre
- [X] T008 [P] Configurar `jacoco-maven-plugin` con `check` (≥ 90 % en `gymchat-domain` y `gymchat-application`) y `report-aggregate` (≥ 80 % global) en `pom.xml` padre y `gymchat-bootstrap/pom.xml`
- [X] T009 [P] Configurar perfiles `mutation` (`pitest-maven` sobre `gymchat-domain`, umbral 75 %), `security` (`dependency-check-maven`, `failBuildOnCVSS=7`) y `docker` en `pom.xml` padre
- [X] T010 Copiar los contratos a `gymchat-contracts/src/main/resources/api/gymchat-api.yaml` y `gymchat-contracts/src/main/resources/api/gymchat-realtime.yaml` desde [contracts/](contracts/) y completar las descripciones de operación, `tags`, `contact` y `license` para eliminar los 41 avisos de Spectral
- [X] T011 Configurar `openapi-generator-maven-plugin` en `gymchat-contracts/pom.xml` (fase `generate-sources`, `interfaceOnly=true`, `useJakartaEe=true`, `useBeanValidation=true`, salida en `target/generated-sources`, paquetes `com.gymchat.contracts.api` y `com.gymchat.contracts.model`) (R-02)
- [X] T012 [P] Crear `.spectral.yaml` (`spectral:oas`, `spectral:asyncapi`) y el pipeline `.github/workflows/ci.yml` con el orden: Spectral → `./mvnw clean verify` → build de imagen → Trivy (Constitución §Flujo)
- [X] T013 [P] Crear `.gitignore` de Maven (`target/`, sin ignorar `.mvn/wrapper/`) y `.editorconfig`
- [X] T014 Crear `bootstrap/GymChatApplication.java` (`@SpringBootApplication`), `gymchat-bootstrap/src/main/resources/application.yaml` (`ddl-auto=validate`, datasource y JWT issuer por variables de entorno) y declarar `spring-boot-maven-plugin` solo en `gymchat-bootstrap/pom.xml`
- [X] T015 Crear test ArchUnit `bootstrap/architecture/HexagonalArchitectureTest.java` (en tests de bootstrap): dominio y aplicación sin Spring/JPA/Jackson, ningún adaptador depende de otro, convenciones de paquetes `com.gymchat.<capa>`

**Checkpoint Setup (TCP-001)**: `npx @stoplight/spectral-cli lint` sin errores ni avisos y `./mvnw clean verify` en verde con el proyecto vacío.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: dominio base, puertos, identidad, auditoría, errores, persistencia base y STOMP autenticado. Bloquea todas las historias.

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

### Tests primero (Red)

- [X] T016 [P] Tests de value objects en `domain/user/UserIdTest.java`, `domain/user/ActorTest.java`, `domain/conversation/ConversationIdTest.java`, `domain/message/MessageIdTest.java`, `domain/message/SequenceTest.java`, `domain/shared/ReasonTest.java` (reglas de data-model.md §1: `UserId`, `ConversationId`, `MessageId`, `Sequence`, `Reason`, `Actor`)
- [X] T017 [P] Test del limitador en `application/ratelimit/TokenBucketRateLimiterTest.java` (30 mensajes/min, 20 adjuntos/h, 10 reportes/h configurables, con `Clock` fijo; R-13)
- [X] T018 [P] Tests de sincronización en `application/service/SyncGymUserServiceTest.java` y `application/service/SyncTrainerRelationshipServiceTest.java` (idempotencia por `eventId`, alta en el canal de avisos al activar usuario; data-model.md `GymUser.role`, `GymUser.active`)
- [X] T019 [P] Test de integración `persistence/FoundationPersistenceIT.java` (Testcontainers PostgreSQL 16): Flyway aplica `V1`, `gym_users`, `trainer_relationships`, `audit_events`, `integration_events` y el canal `INSTITUTIONAL` existen
- [X] T020 [P] Test de contrato `rest/integration/IntegrationApiIT.java`: `PUT /integrations/users/{userId}` y `PUT|DELETE /integrations/trainer-relationships/{trainerId}/{memberId}` contra el OpenAPI, con scope `gymchat.integration` y 403 sin él
- [X] T021 [P] Test `rest/error/ProblemDetailsIT.java`: errores de dominio → `application/problem+json` con `type` de R-18 y `correlationId`
- [X] T022 [P] Test `ws/StompAuthenticationIT.java`: CONNECT sin JWT o con JWT inválido es rechazado; con JWT válido queda autenticado y recibe en `/user/queue/errors`

### Implementación

- [X] T023 [P] Implementar value objects como `record` en `domain/user/UserId.java`, `domain/user/Role.java`, `domain/user/Actor.java`, `domain/conversation/ConversationId.java`, `domain/message/MessageId.java`, `domain/message/Sequence.java`, `domain/shared/Reason.java` (data-model.md §1 `UserId`, `Role`, `Actor`, `ConversationId`, `MessageId`, `Sequence`, `Reason`)
- [X] T024 [P] Crear `domain/event/DomainEvent.java` (sealed interface) y `domain/shared/DomainException.java` con subtipos tipados (`ForbiddenException`, `PairNotAllowedException`, `ConversationNotWritableException`, `UserBlockedException`, `InvalidAttachmentException`, `RateLimitedException`)
- [X] T025 [P] Crear `domain/user/GymUser.java` y `domain/user/TrainerRelationship.java` (data-model.md `GymUser.userId`, `GymUser.displayName`, `GymUser.role`, `GymUser.active`, `GymUser.erased`)
- [X] T026 Crear puertos de salida base en `application/port/out/UserDirectory.java`, `application/port/out/AuditLog.java`, `application/port/out/EventPublisher.java`, `application/port/out/ClockPort.java`, `application/port/out/IntegrationEventLog.java`
- [X] T027 [P] Implementar `application/ratelimit/TokenBucketRateLimiter.java` y `application/ratelimit/RateLimitPolicy.java` (R-13)
- [X] T028 Implementar `application/port/in/SyncGymUserUseCase.java`, `application/port/in/SyncTrainerRelationshipUseCase.java` y sus servicios en `application/service/SyncGymUserService.java`, `application/service/SyncTrainerRelationshipService.java` (R-05)
- [X] T029 Crear migración `migration/V1__foundation.sql`: `gym_users`, `trainer_relationships`, `audit_events` (solo inserciones), `integration_events` y fila del canal de avisos en `conversations` (crear aquí la tabla `conversations` con las columnas de data-model.md `Conversation.kind`, `Conversation.groupType`, `Conversation.name`, `Conversation.classRef`, `Conversation.state`, `Conversation.lastSeq`, `Conversation.lastMessageAt`, `Conversation.createdBy`) (R-09, R-14)
- [X] T030 [P] Implementar entidades JPA, repositorios Spring Data y mappers MapStruct en `persistence/user/` (`GymUserEntity`, `GymUserJpaRepository`, `JpaUserDirectory`, `GymUserMapper`) y `persistence/audit/` (`AuditEventEntity`, `JpaAuditLog`) (data-model.md `AuditEvent.type`, `AuditEvent.actor`, `AuditEvent.reason`)
- [X] T031 [P] Implementar `persistence/integration/JpaIntegrationEventLog.java` (tabla `integration_events`, idempotencia R-05)
- [X] T032 Configurar seguridad en `bootstrap/security/SecurityConfig.java`: OAuth2 Resource Server JWT, rol desde claim `roles`, scope `gymchat.integration` para `/api/v1/integrations/**`, TLS exigido fuera de `local`
- [X] T033 [P] Implementar `rest/error/ProblemDetailsAdvice.java` (mapeo de `DomainException` a RFC 9457 con los `type` de R-18) y `rest/support/CurrentUser.java`
- [X] T034 [P] Implementar `rest/integration/IntegrationController.java` (interfaz generada `IntegrationsApi`: usuarios y relaciones)
- [X] T035 Configurar STOMP en `ws/config/WebSocketConfig.java` (endpoint `/ws`, simple broker `/queue`, prefijo `/app`, destinos `/user`, heartbeat 10 s) y `ws/security/JwtChannelInterceptor.java` (JWT en CONNECT) (R-03, R-11)
- [X] T036 [P] Implementar `ws/error/StompErrorHandler.java` (errores a `/user/queue/errors` con `RealtimeError`) y `ws/publish/StompEventPublisher.java` (implementa `EventPublisher`, envía a `/user/queue/events`)
- [X] T037 [P] Configurar correlation-id en `bootstrap/observability/CorrelationIdFilter.java` (cabecera `X-Correlation-Id`, MDC) y su equivalente STOMP en `ws/observability/CorrelationIdChannelInterceptor.java`; logs JSON con `logging.structured.format.console=ecs` en `application.yaml` (R-20)
- [X] T038 Wiring de casos de uso en `bootstrap/config/ApplicationConfig.java` (beans de servicios de aplicación, `Clock`, `RateLimitPolicy` desde `gymchat.rate-limits.*`)

**Checkpoint Fundacional (TCP-002, TCP-003)**: dominio compila sin Spring (Enforcer), ArchUnit en verde, T016–T022 en verde.

**Notas de implementación (Fases 1 y 2)**: desviaciones respecto al texto de las tareas, ya aplicadas:

- T003: se usa Spring Boot 4.2.0 (última estable; Framework 7.1, Security 7.2, Jackson 3) en lugar de 4.0.x.
- T012: el workflow vive en `.github/workflows/ci.yml` de la raíz del repositorio git (GitHub solo lee esa ruta) y trabaja en `chat-gym/`.
- T024: `DomainEvent` aún no es `sealed`: no hay eventos concretos hasta US1/US2; se sellará cuando existan.
- T029: `participants` se crea en V1 (no en V2) porque la sincronización de usuarios ya registra la pertenencia al canal de avisos (R-09). La V2 de T046 solo añadirá `private_pairs`.
- T030: los adaptadores JPA hacen `saveAndFlush` porque otros adaptadores escriben por JDBC en la misma transacción (FK `participants → gym_users`). `PersistenceConfig` declara `@EntityScan`/`@EnableJpaRepositories` del propio adaptador.
- T031: implementado como `JdbcIntegrationEventLog` (`insert … on conflict do nothing`), sin entidad JPA.
- T032: cada adaptador declara su cadena de seguridad (`rest/security/RestSecurityConfig` para `/api/**`, `ws/security/WebSocketSecurityConfig` para `/ws/**`); `bootstrap/security/SecurityConfig` aporta el `JwtAuthenticationConverter` (claim `roles` → `ROLE_x`, scopes → `SCOPE_x`), la cadena de Actuator (solo sondas públicas) y una cadena final que deniega todo lo demás. El TLS se exige con `gymchat.security.require-https`.
- T033: estados HTTP de R-18: `invalid-value` 400, `forbidden`/`user-blocked` 403, `not-found` 404, `conversation-archived` 409, `pair-not-allowed`/`attachment-invalid` 422, `rate-limited` 429, `unauthorized` 401, `internal-error` 500 (sin detalles internos).
- T038: los casos de uso se envuelven en transacciones con proxies JDK sobre su interfaz (`bootstrap/config/TransactionalUseCases`), sin anotar la capa de aplicación.

---

## Phase 3: User Story 1 - Iniciar una conversación privada (Priority: P1) 🎯 MVP

**Goal**: un socio inicia (o reutiliza) una conversación privada con un entrenador o con recepción; entrenador (con relación activa) y recepción también pueden iniciarla (FR-001, FR-002).

**Independent Test**: escenarios 1–4 de [quickstart.md](quickstart.md).

### Tests for User Story 1 ⚠️

> Write these tests FIRST, ensure they FAIL before implementation

- [ ] T039 [P] [US1] Tests de dominio en `domain/conversation/ConversationTest.java` y `domain/conversation/PairPolicyTest.java`: pares permitidos `MEMBER`↔`TRAINER`/`STAFF`, rechazados `MEMBER`↔`MEMBER`, `TRAINER`↔`TRAINER`, `STAFF`↔`STAFF`; entrenador sin relación activa rechazado; exactamente 2 participantes (data-model.md `Conversation.kind`, `Conversation.participants`)
- [ ] T040 [P] [US1] Test `application/service/StartPrivateConversationServiceTest.java`: reutiliza la existente, audita `CONVERSATION_CREATED`, publica `ConversationCreatedEvent`
- [ ] T041 [P] [US1] Test de contrato `rest/conversation/StartPrivateConversationIT.java` (`POST /conversations/private`: 201, 200 al repetir, `/problems/pair-not-allowed`)
- [ ] T042 [P] [US1] Test de integración `persistence/conversation/ConversationPersistenceIT.java`: unicidad de `private_pairs` con dos creaciones concurrentes (caso límite)

### Implementation for User Story 1

- [ ] T043 [P] [US1] Implementar `domain/conversation/Conversation.java`, `domain/conversation/Participant.java`, `domain/conversation/ConversationKind.java`, `domain/conversation/ConversationState.java`, `domain/conversation/PairPolicy.java` (data-model.md `Conversation.id`, `Conversation.kind`, `Conversation.state`, `Conversation.createdBy`, `Conversation.createdAt`, `Conversation.participants`, `Participant.userId`, `Participant.joinedAt`)
- [ ] T044 [P] [US1] Crear `domain/event/ConversationCreatedEvent.java` y `domain/event/ParticipantJoinedEvent.java`
- [ ] T045 [US1] Crear `application/port/out/ConversationRepository.java` y `application/port/in/StartPrivateConversationUseCase.java`; implementar `application/service/StartPrivateConversationService.java`
- [ ] T046 [US1] Crear migración `migration/V2__conversations_participants.sql`: `private_pairs` y `participants` con las columnas de data-model.md `Participant.joinedAt`, `Participant.leftAt`, `Participant.leftReason`, `Participant.visibleUpToSeq`, `Participant.lastDeliveredSeq`, `Participant.lastReadSeq`
- [ ] T047 [US1] Implementar `persistence/conversation/ConversationEntity.java`, `persistence/conversation/ParticipantEntity.java`, `persistence/conversation/PrivatePairEntity.java`, `persistence/conversation/ConversationMapper.java` (MapStruct) y `persistence/conversation/JpaConversationRepository.java`
- [ ] T048 [US1] Implementar `rest/conversation/ConversationController.java` (`startPrivateConversation`, `getConversation`) sobre la interfaz generada `ConversationsApi`
- [ ] T049 [US1] Archivado al salir el entrenador/empleado: en `application/service/SyncGymUserService.java`, al marcar `active=false`, archivar sus conversaciones privadas con `Actor` `SYSTEM` (US1 esc. 4, FR-024)

**Checkpoint**: US1 funciona sola: conversaciones privadas creadas, reutilizadas y protegidas.

---

## Phase 4: User Story 2 - Enviar y recibir mensajes en tiempo real (Priority: P1) 🎯 MVP

**Goal**: enviar mensajes de texto y/o adjunto, entrega en tiempo real, idempotencia, inmutabilidad (FR-007, FR-008, FR-011, FR-023, FR-028).

**Independent Test**: escenarios 5, 6 y 15 de [quickstart.md](quickstart.md).

### Tests for User Story 2 ⚠️

- [ ] T050 [P] [US2] Tests de dominio en `domain/message/MessageContentTest.java`, `domain/message/MessageTest.java`, `domain/message/AttachmentSpecTest.java`: NFC, límite 4.000, caracteres de control, vacío solo con adjunto, firmas JPEG/PNG/PDF y tamaños (data-model.md §1 `MessageContent`, `AttachmentSpec`; `Message.content`, `Message.attachmentId`)
- [ ] T051 [P] [US2] Tests de dominio en `domain/conversation/ConversationWriteRulesTest.java`: solo se escribe en `ACTIVE`, participante activo, siguiente `seq` (data-model.md `Conversation.state`, `Conversation.lastSeq`, `Message.seq`)
- [ ] T052 [P] [US2] Test `application/service/SendMessageServiceTest.java`: idempotencia por `clientMessageId`, bloqueo de usuario, rate limit, auditoría, `MessageSentEvent`
- [ ] T053 [P] [US2] Test `application/service/UploadAttachmentServiceTest.java`: adjunto `PENDING`, tipo real vs declarado, límites (data-model.md `Attachment.mediaType`, `Attachment.sizeBytes`, `Attachment.status`)
- [ ] T054 [P] [US2] Test de contrato STOMP `ws/message/SendMessageStompIT.java`: comando en `/app/conversations/{id}/messages`, `MESSAGE_CREATED` en `/user/queue/events` validado con el esquema JSON del contrato; errores en `/user/queue/errors` (R-02)
- [ ] T055 [P] [US2] Test de contrato `rest/attachment/AttachmentApiIT.java` (`POST /conversations/{id}/attachments`, `GET /attachments/{id}/content`; PNG 6 MB rechazado, PDF 2 MB aceptado, no participante 403)
- [ ] T056 [P] [US2] Test de integración `persistence/message/MessagePersistenceIT.java`: `seq` sin huecos ni duplicados con envíos concurrentes, unicidad de `clientMessageId` (R-06, R-07)

### Implementation for User Story 2

- [ ] T057 [P] [US2] Implementar `domain/message/Message.java`, `domain/message/MessageContent.java`, `domain/message/ClientMessageId.java`, `domain/message/MessageVisibility.java` (data-model.md `Message.id`, `Message.conversationId`, `Message.seq`, `Message.authorId`, `Message.clientMessageId`, `Message.content`, `Message.sentAt`, `Message.visibility`)
- [ ] T058 [P] [US2] Implementar `domain/message/Attachment.java`, `domain/message/AttachmentSpec.java`, `domain/message/AttachmentId.java` con detección por firma de bytes (data-model.md `Attachment.id`, `Attachment.conversationId`, `Attachment.uploaderId`, `Attachment.mediaType`, `Attachment.fileName`, `Attachment.sizeBytes`, `Attachment.status`; R-10)
- [ ] T059 [US2] Añadir a `domain/conversation/Conversation.java` la asignación de `seq` y las reglas de escritura; crear `domain/event/MessageSentEvent.java`
- [ ] T060 [US2] Crear `application/port/out/MessageRepository.java`, `application/port/out/AttachmentStore.java`, `application/port/out/UserBlockQuery.java`; puertos de entrada `SendMessageUseCase`, `UploadAttachmentUseCase`, `DownloadAttachmentUseCase` en `application/port/in/`
- [ ] T061 [US2] Implementar `application/service/SendMessageService.java` (transacción: bloqueo de fila de la conversación, `seq`, adjunto `ATTACHED`, auditoría; evento tras commit)
- [ ] T062 [US2] Implementar `application/service/UploadAttachmentService.java` y `application/service/DownloadAttachmentService.java`
- [ ] T063 [US2] Crear migración `migration/V3__messages_attachments.sql`: `messages` (únicos `(conversation_id, seq)` y `(conversation_id, author_id, client_message_id)`), `attachments`, `attachment_contents` (`bytea`)
- [ ] T064 [P] [US2] Implementar `persistence/message/MessageEntity.java`, `persistence/message/MessageMapper.java`, `persistence/message/JpaMessageRepository.java`
- [ ] T065 [P] [US2] Implementar `persistence/attachment/AttachmentEntity.java`, `persistence/attachment/AttachmentContentEntity.java`, `persistence/attachment/JpaAttachmentStore.java` (streaming de `bytea`)
- [ ] T066 [US2] Implementar `ws/message/MessageStompController.java` (`@MessageMapping("/conversations/{conversationId}/messages")`) y la distribución de `MESSAGE_CREATED` a los participantes activos en `ws/publish/StompEventPublisher.java`
- [ ] T067 [US2] Implementar `rest/attachment/AttachmentController.java` (multipart, límites en `application.yaml`: `spring.servlet.multipart.max-file-size=10MB`)
- [ ] T068 [US2] Tarea programada `bootstrap/scheduling/PendingAttachmentCleanupJob.java`: borra adjuntos `PENDING` de más de 24 h (R-10)

**Checkpoint (TCP-004)**: US1 + US2 = MVP: socio ↔ entrenador y socio ↔ recepción intercambian mensajes en tiempo real.

---

## Phase 5: User Story 3 - Conversaciones, historial y pendientes de lectura (Priority: P2)

**Goal**: lista de conversaciones con no leídos, historial por cursor, estados ENVIADO/ENTREGADO/LEIDO (FR-009, FR-010, FR-012, FR-013).

**Independent Test**: escenario 7 de [quickstart.md](quickstart.md).

### Tests for User Story 3 ⚠️

- [ ] T069 [P] [US3] Tests de dominio en `domain/conversation/ReadWatermarksTest.java`: marcas solo avanzan, cálculo de estado por destinatario y de no leídos sin contar mensajes propios (data-model.md `Participant.lastDeliveredSeq`, `Participant.lastReadSeq`; R-08)
- [ ] T070 [P] [US3] Tests `application/service/GetHistoryServiceTest.java` y `application/service/ListConversationsServiceTest.java`: cursor `before`/`after`, límite 1–100, visibilidad hasta `visibleUpToSeq` (data-model.md `Participant.visibleUpToSeq`), D12 (historial previo visible)
- [ ] T071 [P] [US3] Test `application/service/MarkReadServiceTest.java`: `MarkDelivered` al entregar o descargar historial, `MarkRead` al abrir (D18)
- [ ] T072 [P] [US3] Tests de contrato `rest/conversation/ConversationQueriesIT.java` (`GET /conversations`, `GET /conversations/{id}/messages`, `GET …/receipts`) y STOMP `ws/receipt/MarkReadStompIT.java` (`/app/conversations/{id}/read` → `RECEIPT_UPDATED`)
- [ ] T073 [P] [US3] Test de integración `persistence/message/HistoryPaginationIT.java`: sin duplicados ni omisiones al llegar mensajes durante la paginación; primera página < 1 s con 100.000 mensajes (SC-004)

### Implementation for User Story 3

- [ ] T074 [US3] Añadir marcas y cálculo de estados en `domain/conversation/Participant.java` y `domain/message/DeliveryStatus.java`; crear `domain/event/MessageDeliveredEvent.java` y `domain/event/MessageReadEvent.java`
- [ ] T075 [P] [US3] Implementar `application/support/Cursor.java` (cursor opaco que codifica `seq`, R-06)
- [ ] T076 [US3] Implementar casos de uso `ListConversations`, `GetHistory`, `MarkDelivered`, `MarkRead`, `GetReadReceipts` en `application/port/in/` y `application/service/`
- [ ] T077 [US3] Añadir consultas paginadas por `seq` e índices en `persistence/message/JpaMessageRepository.java` y `persistence/conversation/JpaConversationRepository.java` (lista por `last_message_at`, no leídos con `last_seq - last_read_seq`)
- [ ] T078 [US3] Implementar `rest/conversation/ConversationQueryController.java` (`listConversations`, `getHistory`, `getReadReceipts`)
- [ ] T079 [US3] Implementar `ws/receipt/ReadStompController.java` y la emisión de `RECEIPT_UPDATED` a los participantes; marcar ENTREGADO al enviar `MESSAGE_CREATED` a una sesión activa

**Checkpoint (TCP-005)**: historial consultable y contadores correctos; US1–US2 siguen en verde.

---

## Phase 6: User Story 4 - Conversaciones grupales (Priority: P2)

**Goal**: grupos clase/programa/reto/evento creados por STAFF/ADMIN o automáticamente por inscripción; abandonar, añadir, expulsar (FR-003–FR-006, FR-019, FR-026).

**Independent Test**: escenarios 8 y 9 de [quickstart.md](quickstart.md).

### Tests for User Story 4 ⚠️

- [ ] T080 [P] [US4] Tests de dominio en `domain/conversation/GroupRulesTest.java`: tipos de grupo, nombre 1–100, `classRef` obligatorio en `CLASS`, no abandonar `INSTITUTIONAL`, salida con `visibleUpToSeq`, reingreso (data-model.md `Conversation.groupType`, `Conversation.name`, `Conversation.classRef`, `Participant.leftReason`, `Participant.visibleUpToSeq`)
- [ ] T081 [P] [US4] Tests `application/service/CreateGroupServiceTest.java`, `application/service/LeaveGroupServiceTest.java`, `application/service/ManageParticipantsServiceTest.java`: solo STAFF/ADMIN crean y añaden; MEMBER/TRAINER rechazados (D5)
- [ ] T082 [P] [US4] Test `application/service/SyncClassEnrollmentServiceTest.java`: primer `ENROLLED` crea el grupo, siguientes lo incorporan, `CANCELLED` retira con `UNENROLLED`, eventos duplicados idempotentes, abandono voluntario no se revierte (FR-026)
- [ ] T083 [P] [US4] Tests de contrato `rest/group/GroupApiIT.java` (`POST /groups`, `POST|GET …/participants`, `POST …/leave`) e `rest/integration/ClassEnrollmentApiIT.java` (`POST /integrations/class-enrollments`)

### Implementation for User Story 4

- [ ] T084 [US4] Añadir a `domain/conversation/Conversation.java` creación de grupo, alta, abandono y reingreso; crear `domain/conversation/GroupType.java`, `domain/conversation/LeftReason.java` y `domain/event/ParticipantRemovedEvent.java` (data-model.md `Conversation.groupType`, `Participant.leftReason`)
- [ ] T085 [US4] Implementar casos de uso `CreateGroup`, `AddParticipants`, `LeaveGroup`, `GetParticipants`, `SyncClassEnrollment` en `application/port/in/` y `application/service/`
- [ ] T086 [US4] Crear migración `migration/V4__groups.sql`: índice único parcial `(class_ref)` para `group_type='CLASS'` e índice `(user_id, left_at)` en `participants`
- [ ] T087 [US4] Implementar `rest/group/GroupController.java` (`createGroup`, `addParticipants`, `listParticipants`, `leaveGroup`) y añadir `syncClassEnrollment` a `rest/integration/IntegrationController.java`
- [ ] T088 [US4] Emitir `CONVERSATION_CHANGED` en altas y bajas desde `ws/publish/StompEventPublisher.java`; los participantes retirados dejan de recibir eventos

**Checkpoint (TCP-007, parte grupos)**: grupos manuales y automáticos funcionan; MEMBER no puede crear grupos.

---

## Phase 7: User Story 5 - Anuncios institucionales (Priority: P2)

**Goal**: STAFF/ADMIN publican en el canal de avisos único; nadie responde ni lo abandona (FR-015, R-09).

**Independent Test**: escenario 10 de [quickstart.md](quickstart.md).

### Tests for User Story 5 ⚠️

- [ ] T089 [P] [US5] Test `application/service/PublishAnnouncementServiceTest.java`: solo STAFF/ADMIN; MEMBER/TRAINER rechazados y auditados; anuncio = mensaje del grupo `INSTITUTIONAL`
- [ ] T090 [P] [US5] Test de contrato `rest/announcement/AnnouncementApiIT.java` (`GET|POST /announcements`) y STOMP `ws/announcement/AnnouncementStompIT.java` (enviar a la conversación institucional como MEMBER → error; anuncio llega a todos los conectados < 5 s, SC-006)

### Implementation for User Story 5

- [ ] T091 [US5] Añadir al dominio la regla "solo STAFF/ADMIN escriben en `INSTITUTIONAL`" en `domain/conversation/Conversation.java`
- [ ] T092 [US5] Implementar `application/port/in/PublishAnnouncementUseCase.java`, `application/port/in/ListAnnouncementsUseCase.java` y `application/service/AnnouncementService.java` (reutiliza `SendMessageService`)
- [ ] T093 [US5] Implementar `rest/announcement/AnnouncementController.java`

**Checkpoint (TCP-007)**: grupos y anuncios funcionales; US1–US4 siguen en verde.

---

## Phase 8: User Story 6 - Disponibilidad de los participantes (Priority: P3)

**Goal**: ONLINE/OFFLINE visible solo para quien comparte conversación; sin opción de ocultarse (FR-014, R-11).

**Independent Test**: escenario 11 de [quickstart.md](quickstart.md).

### Tests for User Story 6 ⚠️

- [ ] T094 [P] [US6] Test `application/service/PresenceServiceTest.java`: multi-dispositivo (ONLINE con ≥ 1 sesión), eventos solo en transiciones 0↔1, destinatarios = usuarios con conversación compartida
- [ ] T095 [P] [US6] Test STOMP `ws/presence/PresenceStompIT.java`: desconexión limpia → `PRESENCE_CHANGED` OFFLINE < 5 s (SC-009); usuario sin conversación compartida no recibe nada

### Implementation for User Story 6

- [ ] T096 [US6] Crear `application/port/out/PresenceRegistry.java`, `application/port/in/TrackPresenceUseCase.java` y `application/service/PresenceService.java`
- [ ] T097 [US6] Implementar `ws/presence/InMemoryPresenceRegistry.java` y `ws/presence/StompSessionEventsListener.java` (`SessionConnectedEvent`/`SessionDisconnectEvent`)
- [ ] T098 [US6] Incluir la presencia en `GET /conversations/{id}/participants` en `rest/group/GroupController.java` mediante `GetParticipants`

**Checkpoint (TCP-006)**: lectura (US3) y presencia sincronizadas entre participantes.

---

## Phase 9: User Story 7 - Moderación, supervisión y estados de conversación (Priority: P3)

**Goal**: reportes, ocultar mensajes, expulsar, bloquear, estados ACTIVA/ARCHIVADA/CERRADA, lectura de ADMIN auditada y supresión de datos (FR-016, FR-017, FR-021, FR-024, FR-025, FR-027).

**Independent Test**: escenarios 12, 13, 14 y 16 de [quickstart.md](quickstart.md).

### Tests for User Story 7 ⚠️

- [ ] T099 [P] [US7] Tests de dominio `domain/conversation/ConversationStateTransitionsTest.java`: transiciones y permisos de FR-024 (STAFF/ADMIN archivan y reactivan; solo ADMIN cierra y reabre; mensaje nuevo no reactiva) (data-model.md `Conversation.state`)
- [ ] T100 [P] [US7] Tests de dominio `domain/moderation/ReportTest.java` y `domain/moderation/UserBlockTest.java`: reporte único por usuario y mensaje, `PENDING → REVIEWED`; bloqueo vigente según `startsAt`/`endsAt`/levantado (data-model.md `Report.status`, `Report.resolution`, `UserBlock.startsAt`, `UserBlock.endsAt`, `UserBlock.liftedAt`)
- [ ] T101 [P] [US7] Tests `application/service/ModerationServiceTest.java` (ocultar, expulsar, revisar reporte; registro de usuario afectado, fecha, motivo y responsable — CM-002), `application/service/BlockServiceTest.java` y `application/service/ChangeConversationStateServiceTest.java`
- [ ] T102 [P] [US7] Tests `application/service/ArchiveInactiveConversationsServiceTest.java` (90 días configurable, `Actor` `SYSTEM`) y `application/service/EraseUserDataServiceTest.java` (anonimiza `GymUser`, `Message.visibility=ERASED`, borra bytes de adjuntos; data-model.md `Message.visibility`, `GymUser.erased`, `Attachment.status`; R-15)
- [ ] T103 [P] [US7] Test `application/service/AdminSupervisionTest.java`: ADMIN lee cualquier conversación en solo lectura, se audita, no cambia marcas de lectura (FR-017, R-08)
- [ ] T104 [P] [US7] Tests de contrato `rest/moderation/ModerationApiIT.java` (reportes, revisión, ocultar, expulsar, bloqueos), `rest/conversation/ConversationStateApiIT.java` (`POST /conversations/{id}/state`) y `rest/admin/DataErasureApiIT.java`; STOMP `ws/moderation/MessageHiddenStompIT.java` (`MESSAGE_HIDDEN`)

### Implementation for User Story 7

- [ ] T105 [P] [US7] Implementar transiciones en `domain/conversation/Conversation.java` y `domain/event/ConversationStateChangedEvent.java`
- [ ] T106 [P] [US7] Implementar `domain/moderation/Report.java`, `domain/moderation/ReportId.java`, `domain/moderation/UserBlock.java`, `domain/moderation/BlockId.java`, `domain/moderation/ModerationAction.java` y eventos `MessageReportedEvent`, `MessageHiddenEvent`, `UserBlockedEvent`, `UserUnblockedEvent`, `UserDataErasedEvent` en `domain/event/` (data-model.md `Report.id`, `Report.messageId`, `Report.reporterId`, `Report.reason`, `UserBlock.userId`, `UserBlock.reason`, `UserBlock.blockedBy`)
- [ ] T107 [US7] Implementar casos de uso `ReportMessage`, `ReviewReport`, `HideMessage`, `ExpelParticipant`, `BlockUser`, `UnblockUser`, `ChangeConversationState`, `ArchiveInactiveConversations`, `EraseUserData` en `application/port/in/` y `application/service/`; añadir supervisión ADMIN a `application/service/GetHistoryService.java`
- [ ] T108 [US7] Crear migración `migration/V5__moderation.sql`: `reports` (único `(message_id, reporter_id)`), `user_blocks` e índice `(state, last_message_at)` en `conversations`
- [ ] T109 [P] [US7] Implementar persistencia en `persistence/moderation/` (`ReportEntity`, `UserBlockEntity`, mappers MapStruct, `JpaReportRepository`, `JpaUserBlockRepository`) y la consulta de bloqueo vigente para `UserBlockQuery`
- [ ] T110 [US7] Implementar `rest/moderation/ModerationController.java`, `rest/conversation/ConversationStateController.java` y `rest/admin/DataErasureController.java`
- [ ] T111 [US7] Implementar `bootstrap/scheduling/InactiveConversationArchiveJob.java` (diario; `gymchat.conversations.inactivity-days=90` y lista de tipos excluidos configurable, vacía por defecto — R-12, pendiente CHK027)
- [ ] T112 [US7] Emitir `MESSAGE_HIDDEN` y `CONVERSATION_CHANGED` (cambio de estado, expulsión) desde `ws/publish/StompEventPublisher.java`; métrica `gymchat.reports.pending`

**Checkpoint**: todas las historias funcionan de forma independiente.

---

## Phase 10: Polish & Cross-Cutting Concerns

**Purpose**: observabilidad, contenedores, seguridad, rendimiento y documentación.

- [ ] T113 [P] Métricas Micrometer `gymchat.messages.sent`, `gymchat.messages.delivery.latency` (percentil 95), `gymchat.ws.sessions` en `bootstrap/observability/GymChatMetrics.java` (R-20)
- [ ] T114 [P] Configurar Micrometer Tracing con el puente OpenTelemetry en `gymchat-bootstrap/pom.xml` y `application.yaml` (exportador por variables de entorno)
- [ ] T115 [P] Test `bootstrap/observability/LogPrivacyIT.java`: los logs JSON llevan `correlationId` y no contienen texto de mensajes, nombres ni contenido de adjuntos (Principio VII, quickstart 17)
- [ ] T116 [P] Crear `Dockerfile` multi-stage (JDK 25 → JRE 25, `dependency:go-offline`, `package -pl gymchat-bootstrap -am`, usuario no-root, `HEALTHCHECK` en `/actuator/health/liveness`, capas `-Djarmode=tools extract --layers`) (R-21) y el perfil `docker` que lo construye
- [ ] T117 [P] Crear `compose.yaml` (app + `postgres:16`; perfil `auth` con Keycloak) y `docker/keycloak/gymchat-realm.json` con `socio1`, `socio2`, `coach1`, `recepcion1`, `admin1` y el cliente `gym-system` (R-17)
- [ ] T118 Prueba de carga `gymchat-bootstrap/src/test/java/com/gymchat/bootstrap/load/WebSocketLoadIT.java` (perfil de carga, fuera de `verify`): 1.000 conexiones STOMP y p95 de entrega < 300 ms (SC-002, SC-003, RT-001)
- [ ] T119 Ejecutar `./mvnw -Pmutation verify` (PIT ≥ 75 % en `gymchat-domain`) y añadir tests para mutantes supervivientes en `gymchat-domain/src/test/java/com/gymchat/domain/`
- [ ] T120 Ejecutar `./mvnw -Psecurity verify` (sin CVSS ≥ 7) y escanear la imagen con Trivy; registrar el resultado en `specs/001-mensajeria-tiempo-real/checklists/feature-001.md`
- [ ] T121 Validar todos los escenarios de [quickstart.md](quickstart.md) contra `docker compose --profile auth up`
- [ ] T122 Actualizar `specs/001-mensajeria-tiempo-real/spec.md` con las decisiones de negocio pendientes (CHK027, CHK028, CHK029, CHK049) y ajustar `InactiveConversationArchiveJob` si cambian
- [ ] T123 [P] Actualizar `docs/prompts/features/02-clarify.md` (pendientes ya resueltos) y marcar como revisor los ítems de `specs/001-mensajeria-tiempo-real/checklists/feature-001.md`
- [ ] T124 [P] Crear `README.md` del proyecto `chat-gym/` con cómo construir, probar y ejecutar (enlazando a [quickstart.md](quickstart.md))

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: sin dependencias.
- **Foundational (Phase 2)**: depende de Setup; BLOQUEA todas las historias.
- **US1 y US2 (P1)**: US2 necesita las conversaciones de US1 (T043–T047) para tener dónde escribir.
- **US3, US4, US5 (P2)**: dependen de US2 (mensajes). US4 y US5 son independientes entre sí; US5 usa el grupo `INSTITUTIONAL` creado en V1.
- **US6 (P3)**: depende solo de Foundational + US1 (conversaciones compartidas); puede ir en paralelo con P2.
- **US7 (P3)**: depende de US2 (mensajes que moderar) y de US4 (expulsar de grupos).
- **Polish**: tras las historias deseadas. T118 y T121 al final.

```text
Setup → Foundational → US1 → US2 ─┬→ US3
                          │       ├→ US4 ─┐
                          │       ├→ US5  ├→ US7 → Polish
                          └→ US6 ─┴───────┘
```

### Within Each User Story

- Tests primero; deben fallar (Red) y quedar en el historial de commits antes de la implementación.
- Dominio → aplicación → migración/persistencia → adaptadores de entrada → eventos en tiempo real.
- `./mvnw clean verify` en verde al cerrar cada fase.

### Parallel Opportunities

- Setup: T005–T009, T012, T013.
- Foundational: todos los tests T016–T022; T023–T025, T027, T030, T031, T033, T034, T036, T037.
- En cada historia, todas las tareas de test `[P]`; las de dominio y persistencia `[P]` entre sí.
- Tras US2: US3, US4, US5 y US6 en paralelo por distintas personas.

---

## Parallel Example: User Story 2

```bash
# Tests (Red) en paralelo:
Task: "Tests de dominio MessageContentTest/MessageTest/AttachmentSpecTest en gymchat-domain"
Task: "SendMessageServiceTest en gymchat-application"
Task: "SendMessageStompIT en gymchat-adapter-in-websocket"
Task: "AttachmentApiIT en gymchat-adapter-in-rest"
Task: "MessagePersistenceIT en gymchat-adapter-out-persistence"

# Dominio en paralelo:
Task: "Message, MessageContent, ClientMessageId, MessageVisibility en domain/message/"
Task: "Attachment, AttachmentSpec, AttachmentId en domain/message/"
```

---

## Implementation Strategy

### MVP First (US1 + US2)

1. Phase 1 Setup → TCP-001.
2. Phase 2 Foundational → TCP-002/TCP-003.
3. Phase 3 US1 + Phase 4 US2 → TCP-004.
4. **STOP and VALIDATE**: escenarios 1–6 y 15 de [quickstart.md](quickstart.md).

### Incremental Delivery

1. MVP (US1 + US2) → demo.
2. US3 (historial y lectura) → demo.
3. US4 + US5 (grupos y anuncios) → demo.
4. US6 (presencia) y US7 (moderación y estados) → demo.
5. Polish → Definición de Hecho de la constitución.

### Decisiones pendientes que afectan a tareas

- T111 y T122 dependen de CHK027/CHK028 (archivado del canal de avisos y grupos de clase).
- T102 depende de CHK029 (supresión frente a inmutabilidad); se implementa según R-15 salvo que
  negocio decida otra cosa.

---

## Notes

- [P] tasks = different files, no dependencies
- [Story] label maps task to specific user story for traceability
- Each user story should be independently completable and testable
- Verify tests fail before implementing
- Commit after each task or logical group
- Stop at any checkpoint to validate story independently
- Avoid: vague tasks, same file conflicts, cross-story dependencies that break independence
