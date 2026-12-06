# Research: Mensajería entre Socios y Personal del Gimnasio

**Feature**: 001-mensajeria-tiempo-real | **Date**: 2026-12-05 | **Plan**: [plan.md](plan.md)

Fase 0 del plan. Cada decisión resuelve una incógnita del Technical Context o una diferencia
entre `docs/prompts/features/04-plan.md` y la spec/constitución. Formato: Decisión, Razón,
Alternativas.

## R-01. Versiones del stack

- **Decisión**: Java 25 (`maven.compiler.release=25`), Spring Boot 4.0.x (Spring Framework 7),
  PostgreSQL 16, Flyway, MapStruct, ArchUnit, Testcontainers, JaCoCo, PIT, Spotless y Checkstyle.
  Versiones gestionadas por el BOM `spring-boot-dependencies` y, para lo que el BOM no cubre, en
  `<properties>` del POM padre. Se fija la última versión de parche disponible al crear el POM.
- **Razón**: Principio IV. El BOM garantiza la convergencia de dependencias que exige el Enforcer.
- **Alternativas**: fijar versiones a mano para todo (más mantenimiento, rompe `dependencyConvergence`).

## R-02. Contratos de tiempo real y generación de código (TODO de la constitución)

- **Decisión**:
  - Los esquemas de los payloads en tiempo real se escriben **una sola vez** en
    `components/schemas` del OpenAPI (`gymchat-api.yaml`). El AsyncAPI (`gymchat-realtime.yaml`)
    los referencia con `$ref` al OpenAPI.
  - `openapi-generator-maven-plugin` genera interfaces y DTOs (incluidos los de tiempo real)
    desde el OpenAPI, con `interfaceOnly=true`, `useJakartaEe=true` y `useBeanValidation=true`.
  - Spectral valida ambos documentos (`spectral:oas` y `spectral:asyncapi`) en CI antes de
    `./mvnw clean verify`.
  - Las pruebas de contrato STOMP serializan cada payload enviado y lo validan contra el esquema
    JSON del contrato con `com.networknt:json-schema-validator` (scope `test`).
- **Razón**: openapi-generator no genera desde AsyncAPI. Un único origen de esquemas evita que
  REST y tiempo real diverjan, y no añade generadores al build.
- **Alternativas**: AsyncAPI Generator (Node.js en el build, sin generador Java/Jakarta mantenido);
  DTOs de tiempo real escritos a mano (deriva respecto al contrato, viola el Principio I).

## R-03. Transporte en tiempo real

- **Decisión**: WebSocket + STOMP con el *simple broker* en memoria de Spring. El servidor envía
  todos los eventos a la cola privada de cada usuario (`/user/queue/events`) y los errores a
  `/user/queue/errors`. El cliente envía comandos a `/app/...`. No hay suscripciones por
  conversación.
- **Razón**: Principio VIII (sin brokers externos). Al enviar solo a destinos por usuario, la
  autorización se decide en el servidor al distribuir (lista de participantes vigente) y no hace
  falta revalidar suscripciones cuando alguien es expulsado o bloqueado (FR-018, FR-019).
  1.000 conexiones por instancia caben en una instancia con virtual threads.
- **Alternativas**: suscripciones `/topic/conversations/{id}` (autorizar cada SUBSCRIBE y
  revocar al expulsar); broker relay con RabbitMQ (infraestructura extra sin necesidad medida).
- **Límite conocido**: el simple broker no reparte mensajes entre instancias. Escalar
  horizontalmente exigirá un broker relay; se documenta como riesgo RT-001 y no se hace ahora.

## R-04. Identidad y roles

- **Decisión**: Spring Security como OAuth2 Resource Server con JWT (OIDC). `sub` es el `UserId`;
  el rol sale del claim `roles` (`MEMBER`, `TRAINER`, `STAFF`, `ADMIN`). El handshake WebSocket
  exige el JWT (cabecera `Authorization` en el frame STOMP `CONNECT`). GymChat mantiene una
  proyección local de usuarios (`gym_users`: nombre visible, rol, estado activo/inactivo)
  alimentada por el sistema del gimnasio (R-05).
- **Razón**: Principio VI. La proyección local es necesaria para listar participantes, archivar
  cuando un entrenador deja el gimnasio (FR-024) y validar relaciones sin llamar a otro sistema
  en cada mensaje.
- **Alternativas**: consultar el sistema del gimnasio en línea (acopla la latencia de cada
  mensaje a otro sistema).

## R-05. Integración entrante con el sistema del gimnasio

- **Decisión**: endpoints REST bajo `/api/v1/integrations/**`, autenticados con *client
  credentials* y el scope `gymchat.integration`:
  - `PUT /integrations/users/{userId}`: alta o actualización de usuario (rol, nombre, estado).
  - `PUT` y `DELETE /integrations/trainer-relationships/{trainerId}/{memberId}`: relación activa.
  - `POST /integrations/class-enrollments`: inscripción o cancelación (FR-026).
  Cada llamada lleva un `eventId`; los repetidos se ignoran (idempotencia, caso límite de
  avisos duplicados).
- **Razón**: la spec asume que usuarios, relaciones e inscripciones vienen de fuera. Empujar
  cambios a GymChat es lo más simple y no requiere broker.
- **Alternativas**: sondear al sistema del gimnasio (latencia y acoplamiento); mensajería
  asíncrona (broker, Principio VIII).

## R-06. Orden de mensajes y paginación

- **Decisión**: cada mensaje recibe un `seq` (bigint) creciente **por conversación**, asignado
  incrementando `conversations.last_seq` dentro de la misma transacción (bloqueo de fila). El
  historial se pagina por cursor opaco que codifica `seq` (`before`/`after`), nunca por offset.
- **Razón**: todos los participantes ven el mismo orden (caso límite de envíos simultáneos) y la
  paginación no duplica ni omite mensajes (FR-010, Principio VII).
- **Alternativas**: ordenar por timestamp (empates y relojes); secuencia global (contención
  innecesaria).

## R-07. Envío idempotente

- **Decisión**: el cliente genera un `clientMessageId` (UUID) por mensaje. Restricción única
  `(conversation_id, author_id, client_message_id)`; un reintento devuelve el mensaje ya creado.
- **Razón**: FR-011 y caso límite de pérdida de conexión durante el envío.

## R-08. Estados de lectura

- **Decisión**: en vez de una fila por mensaje y destinatario (tabla `message_reads` de
  `04-plan.md`), cada participante guarda dos marcas: `last_delivered_seq` y `last_read_seq`. El
  estado de un mensaje para un destinatario se calcula: `LEIDO` si `seq ≤ last_read_seq`,
  `ENTREGADO` si `seq ≤ last_delivered_seq`, si no `ENVIADO`.
  - ENTREGADO se marca cuando el evento llega a una sesión del destinatario o cuando este
    descarga el historial.
  - LEIDO se marca cuando el destinatario abre la conversación (comando `read` con el último
    `seq` visible), conforme a D18.
  - Las lecturas de `ADMIN` en modo supervisión **no** cambian marcas (no es participante).
  - El contador de no leídos es `last_seq - last_read_seq` excluyendo mensajes propios.
- **Razón**: en el canal de avisos (todos los usuarios) una fila por mensaje y destinatario crece
  sin límite; las marcas son O(1) por participante y bastan para FR-012 y FR-013.
- **Alternativas**: tabla `message_reads` (precisa pero costosa en grupos grandes).

## R-09. Anuncios

- **Decisión**: un anuncio es un mensaje del único grupo de tipo `INSTITUTIONAL` (canal de avisos),
  creado por migración. Todos los usuarios activos son participantes (se añaden al sincronizar el
  usuario, R-05). Solo `STAFF`/`ADMIN` pueden escribir; nadie puede abandonarlo. No existe tabla
  `announcements` separada.
- **Razón**: reutiliza historial, lectura, tiempo real y moderación sin duplicar lógica.
- **Alternativas**: tabla `announcements` de `04-plan.md` (duplica todo el flujo de mensajes).

## R-10. Adjuntos

- **Decisión**: subida por REST multipart a `POST /conversations/{id}/attachments` (adjunto
  pendiente), y el mensaje lo referencia por `attachmentId` al enviarse. Los bytes se guardan en
  PostgreSQL (`bytea`, tabla `attachment_contents` separada de los metadatos). El tipo real se
  valida por firma de bytes (JPEG `FF D8 FF`, PNG `89 50 4E 47`, PDF `25 50 44 46`) sin
  dependencias nuevas; límites 5 MB imagen y 10 MB PDF. Los adjuntos pendientes no usados en 24 h
  se borran.
- **Razón**: FR-028. Guardar en PostgreSQL evita añadir almacenamiento de objetos (Principio VIII)
  y mantiene la misma imagen promovible entre entornos (Principio V). Subir por REST evita frames
  STOMP de 10 MB.
- **Alternativas**: almacenamiento de objetos S3/MinIO (servicio extra; reconsiderar si el volumen
  de adjuntos lo exige); Apache Tika para detectar tipos (dependencia grande para 3 firmas).

## R-11. Presencia

- **Decisión**: registro en memoria de sesiones STOMP por usuario. ONLINE con ≥ 1 sesión,
  OFFLINE con 0. Solo las transiciones 0↔1 generan un evento `PresenceChanged`, enviado a los
  usuarios que comparten conversación. Heartbeat STOMP de 10 s.
- **Razón**: FR-014 y caso límite multi-dispositivo. Una desconexión limpia se refleja al
  instante (SC-009); una caída de red se detecta al fallar el heartbeat.
- **Alternativas**: presencia persistida en base de datos (escrituras constantes sin valor).

## R-12. Archivado automático por inactividad

- **Decisión**: tarea programada diaria que llama al caso de uso `ArchiveInactiveConversations`.
  El plazo es configurable (`gymchat.conversations.inactivity-days`, por defecto 90).
- **Razón**: FR-024.
- **Pendiente de spec**: tal como está escrita, FR-024 también archivaría el canal de avisos y
  los grupos de clase en curso si pasan 90 días sin mensajes (checklist CHK027 y CHK028). El plan
  implementa la spec literal y deja la exclusión preparada como configuración; la decisión de
  negocio sigue abierta.

## R-13. Control de abuso (rate limiting)

- **Decisión**: limitador *token bucket* en memoria por usuario, en `gymchat-application` (Java
  puro con `Clock`). Valores por defecto configurables: 30 mensajes/min, 20 adjuntos/hora,
  10 reportes/hora. Si se supera: Problem Details `429` (REST) o error en `/user/queue/errors`.
- **Razón**: Principio VI. Sin dependencias nuevas; una sola instancia (R-03).
- **Alternativas**: Bucket4j (dependencia extra para una lógica de pocas líneas).

## R-14. Auditoría

- **Decisión**: tabla `audit_events`, solo inserciones, escrita en la misma transacción del caso
  de uso mediante el puerto `AuditLog`. Campos: tipo, actor (usuario o `SYSTEM`), fecha/hora,
  conversación, usuario afectado, motivo. Nunca contenido de mensajes ni adjuntos.
- **Razón**: FR-020, FR-025, CM-002/CM-003 y Principio VII.

## R-15. Supresión de datos (Habeas Data)

- **Decisión**: `ADMIN` registra una solicitud de supresión
  (`POST /admin/data-erasure-requests`). Se ejecuta en una transacción: se anonimiza el usuario en
  `gym_users` y se reemplaza el texto de sus mensajes por una marca de suprimido; se borran los
  bytes de sus adjuntos. Se conservan `seq`, fecha y la existencia del mensaje para no romper el
  historial ajeno. Es la única excepción a la inmutabilidad (FR-023).
- **Razón**: FR-021 y Principio VI.

## R-16. Módulo de notificaciones

- **Decisión**: `gymchat-adapter-out-notification` **no se crea en esta feature**.
- **Razón**: `04-plan.md` le asigna push y email, pero la spec deja las notificaciones por correo
  fuera de alcance y ningún requisito pide push. Principio VIII: no se añaden módulos sin
  necesidad. Se creará en la feature que defina notificaciones push.

## R-17. Autenticación en desarrollo local

- **Decisión**: `docker compose` levanta app + PostgreSQL 16. Un perfil opcional `auth`
  (`docker compose --profile auth up`) añade Keycloak con un realm de prueba (usuarios con los
  cuatro roles y un cliente de integración). Los tests usan `spring-security-test` con JWT
  simulados y no necesitan Keycloak.
- **Razón**: el quickstart necesita tokens reales; Keycloak solo existe en desarrollo, nunca en
  la imagen ni en producción.
- **Alternativas**: firmar JWT con un script propio (frágil y menos realista).

## R-18. Errores

- **Decisión**: REST usa RFC 9457 (`application/problem+json`) con un `type` URI por error de
  negocio (`/problems/conversation-archived`, `/problems/user-blocked`,
  `/problems/pair-not-allowed`, `/problems/attachment-invalid`, `/problems/rate-limited`…). Los
  errores STOMP se envían a `/user/queue/errors` con el mismo esquema `Problem` más el
  `clientMessageId` afectado.

## R-19. Sanitización de contenido

- **Decisión**: el texto se normaliza a Unicode NFC, se rechazan caracteres de control (salvo
  salto de línea y tabulación) y se guarda tal cual. La API lo entrega como texto plano; el
  contrato documenta que los clientes deben mostrarlo sin interpretar HTML ni Markdown (FR-022).

## R-20. Observabilidad

- **Decisión**: logging estructurado nativo de Spring Boot (`logging.structured.format.console=ecs`)
  sin dependencias extra; `correlation-id` desde la cabecera `X-Correlation-Id` (o generado) en
  REST y en la sesión STOMP, puesto en el MDC. Métricas con Micrometer: `gymchat.messages.sent`,
  `gymchat.messages.delivery.latency` (para p95 < 300 ms), `gymchat.ws.sessions`,
  `gymchat.reports.pending`. Trazas con Micrometer Tracing y el puente de OpenTelemetry.

## R-21. Imagen Docker

- **Decisión**: Dockerfile multi-stage (JDK 25 para compilar, JRE 25 mínima para ejecutar,
  usuario no-root, `HEALTHCHECK` sobre `/actuator/health/liveness`, extracción en capas con
  `-Djarmode=tools extract --layers`). No se usa `spring-boot:build-image`.
- **Razón**: Principio V (se elige uno de los dos métodos). Control explícito del usuario no-root
  y del healthcheck.

## R-22. Agregados

- **Decisión**: agregados `Conversation` (contiene sus `Participant` como entidades: pares
  permitidos, membresía, estado, reglas de expulsión y abandono) y `Message` (contenido inmutable,
  adjunto, visibilidad). Agregados pequeños adicionales: `Report`, `UserBlock`. `Participant` no
  es un agregado aparte, como proponía `04-plan.md`.
- **Razón**: las invariantes de membresía (una conversación privada tiene exactamente dos
  interlocutores válidos; no se abandona el canal de avisos) necesitan consistencia con la
  conversación. Separarlos obligaría a coordinar dos agregados en cada alta o baja.

## R-23. Casos de uso que faltaban en `04-plan.md`

`04-plan.md` lista 6 casos de uso; la spec exige además: abandonar grupo, añadir y expulsar
participantes, sincronizar inscripciones, cambiar estado de conversación, archivar por
inactividad, subir y descargar adjuntos, consultar receptores de lectura, presencia, reportar,
ocultar mensaje, bloquear y desbloquear, leer como `ADMIN` y suprimir datos. Todos se incluyen en
[data-model.md](data-model.md) y en los contratos.
