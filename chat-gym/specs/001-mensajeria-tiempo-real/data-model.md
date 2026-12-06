# Data Model: Mensajería entre Socios y Personal del Gimnasio

**Feature**: 001-mensajeria-tiempo-real | **Date**: 2026-12-05 | **Plan**: [plan.md](plan.md)

Modelo de dominio (`gymchat-domain`, Java puro) y su persistencia (`gymchat-adapter-out-persistence`,
tablas creadas solo con Flyway). Las entidades JPA son distintas de las de dominio y se mapean con
MapStruct.

## 1. Value Objects

| Value Object | Regla |
|---|---|
| `UserId` | Texto no vacío (claim `sub` del JWT). |
| `ConversationId`, `MessageId`, `AttachmentId`, `ReportId`, `BlockId` | UUID. |
| `ClientMessageId` | UUID generado por el cliente (idempotencia, R-07). |
| `Role` | `MEMBER`, `TRAINER`, `STAFF`, `ADMIN`. |
| `MessageContent` | Texto NFC, 0–4.000 caracteres (code points), sin caracteres de control salvo `\n` y `\t` (FR-007, R-19). |
| `Sequence` | `long ≥ 1`, creciente por conversación (R-06). |
| `AttachmentSpec` | `JPEG`/`PNG` ≤ 5 MB o `PDF` ≤ 10 MB, tipo validado por firma de bytes (FR-028, R-10). |
| `Reason` | Texto 1–500 caracteres; obligatorio en moderación, bloqueo y cambio de estado. |
| `Actor` | `UserId` o `SYSTEM` (acciones automáticas: FR-024, FR-026). |

Todos son `record` inmutables con validación en el constructor.

## 2. Agregados y entidades

### Conversation (agregado)

| Campo | Tipo | Notas |
|---|---|---|
| `id` | `ConversationId` | |
| `kind` | `PRIVATE` \| `GROUP` | RN-006 |
| `groupType` | `CLASS` \| `PROGRAM` \| `CHALLENGE` \| `EVENT` \| `INSTITUTIONAL` | Solo si `GROUP` (FR-003). |
| `name` | texto 1–100 | Solo grupos. |
| `classRef` | texto | Solo `CLASS`; único (un grupo por clase, FR-026). |
| `state` | `ACTIVE` \| `ARCHIVED` \| `CLOSED` | FR-024 |
| `lastSeq` | `Sequence` (0 si vacía) | R-06 |
| `lastMessageAt` | instante | Para listar y para archivado por inactividad. |
| `createdBy` | `Actor` | |
| `createdAt` | instante | |
| `participants` | lista de `Participant` | |

**Invariantes**
- `PRIVATE`: exactamente 2 participantes activos al crearse, con roles `MEMBER` + `TRAINER` o
  `MEMBER` + `STAFF` (FR-001). Una sola conversación privada por par (restricción única sobre
  el par ordenado).
- Solo se aceptan mensajes en `ACTIVE` (US2 esc. 7).
- No se puede abandonar `INSTITUTIONAL` (FR-005).
- No existe operación de borrado de la conversación (D24).

**Transiciones de estado (FR-024)**

```text
ACTIVE   --archive (STAFF/ADMIN | SYSTEM: salida del entrenador/empleado | 90 días sin mensajes)--> ARCHIVED
ARCHIVED --reactivate (STAFF/ADMIN)--> ACTIVE
ACTIVE | ARCHIVED --close (ADMIN)--> CLOSED
CLOSED   --reopen (ADMIN)--> ACTIVE
```

Toda transición exige `Reason` y emite `ConversationStateChangedEvent`.

### Participant (entidad de Conversation)

| Campo | Tipo | Notas |
|---|---|---|
| `userId` | `UserId` | |
| `joinedAt` | instante | |
| `leftAt` | instante \| null | |
| `leftReason` | `LEFT` \| `EXPELLED` \| `UNENROLLED` \| null | D11, D17, FR-026 |
| `visibleUpToSeq` | `Sequence` \| null | Último `seq` visible tras salir (FR-019). |
| `lastDeliveredSeq` | `Sequence` | R-08 |
| `lastReadSeq` | `Sequence` | R-08 |

Reglas: un participante activo ve todo el historial, incluso anterior a su ingreso (D12). Uno que
salió ve hasta `visibleUpToSeq` y no puede escribir. Volver a un grupo reabre la participación.

### Message (agregado)

| Campo | Tipo | Notas |
|---|---|---|
| `id` | `MessageId` | |
| `conversationId` | `ConversationId` | |
| `seq` | `Sequence` | Único por conversación. |
| `authorId` | `UserId` | |
| `clientMessageId` | `ClientMessageId` | Único por (conversación, autor). |
| `content` | `MessageContent` | Inmutable (FR-023). |
| `attachmentId` | `AttachmentId` \| null | Máximo uno. |
| `sentAt` | instante | |
| `visibility` | `VISIBLE` \| `HIDDEN` \| `ERASED` | `HIDDEN` por moderación; `ERASED` por Habeas Data (R-15). |

Regla: texto vacío solo si hay adjunto. Al pasar a `HIDDEN` o `ERASED` la API no devuelve el
contenido ni el adjunto.

### Attachment

| Campo | Tipo | Notas |
|---|---|---|
| `id` | `AttachmentId` | |
| `conversationId` | `ConversationId` | Solo visible para quien ve la conversación. |
| `uploaderId` | `UserId` | |
| `mediaType` | `image/jpeg` \| `image/png` \| `application/pdf` | |
| `fileName` | texto 1–255 | |
| `sizeBytes` | long | |
| `status` | `PENDING` \| `ATTACHED` \| `ERASED` | Pendientes sin uso > 24 h se borran. |

### Report (agregado)

`id`, `messageId`, `reporterId`, `reason`, `createdAt`, `status` (`PENDING` → `REVIEWED`),
`reviewedBy`, `reviewedAt`, `resolution` (`HIDDEN` \| `NO_ACTION`). Único por (mensaje, quien
reporta).

### UserBlock (agregado)

`id`, `userId`, `reason`, `blockedBy`, `startsAt`, `endsAt` (null = indefinido), `liftedBy`,
`liftedAt`. Un usuario está bloqueado si existe un bloqueo con `startsAt ≤ ahora` sin levantar y
con `endsAt` nulo o futuro (FR-027).

### GymUser (proyección, R-04/R-05)

`userId`, `displayName`, `role`, `active` (pertenece al gimnasio), `erased` (Habeas Data),
`updatedAt`. Relación `TrainerRelationship(trainerId, memberId)` activa o eliminada.

### AuditEvent

`id`, `type`, `actor` (`UserId` o `SYSTEM`), `occurredAt`, `conversationId?`, `affectedUserId?`,
`reason?`, `correlationId`. Sin contenido de mensajes (FR-020).

## 3. Eventos de dominio

| Evento | Se emite cuando |
|---|---|
| `ConversationCreatedEvent` | Se crea una conversación privada o un grupo (manual o automático). |
| `ConversationStateChangedEvent` | ACTIVE/ARCHIVED/CLOSED cambia. |
| `ParticipantJoinedEvent` | Alta manual o por inscripción. |
| `ParticipantRemovedEvent` | Abandono, expulsión o cancelación de inscripción (con motivo). |
| `MessageSentEvent` | Mensaje registrado (ENVIADO). |
| `MessageDeliveredEvent` | Avanza `lastDeliveredSeq` de un participante. |
| `MessageReadEvent` | Avanza `lastReadSeq` de un participante. |
| `MessageReportedEvent` | Se crea un reporte. |
| `MessageHiddenEvent` | Moderación oculta un mensaje. |
| `UserBlockedEvent` / `UserUnblockedEvent` | Bloqueo creado o levantado. |
| `UserDataErasedEvent` | Supresión ejecutada. |

Los eventos se publican tras confirmar la transacción y alimentan la distribución en tiempo
real, la auditoría y las métricas.

## 4. Casos de uso (`gymchat-application`)

| Caso de uso | Actor | FR |
|---|---|---|
| `StartPrivateConversation` | MEMBER, TRAINER (con relación activa), STAFF | FR-001, FR-002 |
| `CreateGroup` | STAFF, ADMIN | FR-003, FR-004 |
| `AddParticipants` / `ExpelParticipant` | STAFF, ADMIN | FR-004, FR-016, FR-019 |
| `LeaveGroup` | Participante | FR-005 |
| `SyncClassEnrollment` | Sistema del gimnasio | FR-026 |
| `SyncGymUser` / `SyncTrainerRelationship` | Sistema del gimnasio | FR-001, FR-024 |
| `SendMessage` | Participante (no bloqueado) | FR-007, FR-008, FR-011, FR-015 |
| `UploadAttachment` / `DownloadAttachment` | Participante | FR-028 |
| `ListConversations` | Usuario autenticado | FR-012 |
| `GetHistory` | Participante o ADMIN (supervisión auditada) | FR-009, FR-010, FR-017, FR-019 |
| `MarkDelivered` / `MarkRead` | Participante | FR-013 |
| `GetReadReceipts` | Participante | FR-013 |
| `GetParticipants` (con presencia) | Participante | FR-006, FR-014 |
| `ChangeConversationState` | STAFF/ADMIN (archivar, reactivar), ADMIN (cerrar, reabrir) | FR-024 |
| `ArchiveInactiveConversations` | SYSTEM | FR-024 |
| `ReportMessage` | Participante (no bloqueado) | FR-025 |
| `ReviewReport` / `HideMessage` | STAFF, ADMIN | FR-016, FR-025 |
| `BlockUser` / `UnblockUser` | STAFF, ADMIN | FR-027 |
| `EraseUserData` | ADMIN | FR-021 |

Todos los casos de uso: validan rol y pertenencia (FR-018), aplican el limitador (R-13), escriben
auditoría en la misma transacción (R-14) y rechazan con errores de dominio tipados que los
adaptadores traducen a Problem Details (R-18).

## 5. Tablas (Flyway, PostgreSQL 16)

| Tabla | Clave / índices principales |
|---|---|
| `gym_users` | PK `user_id`; índice `(role, active)`. |
| `trainer_relationships` | PK `(trainer_id, member_id)`; `active`. |
| `conversations` | PK `id`; único parcial `(class_ref)` donde `group_type='CLASS'`; índice `(state, last_message_at)`. |
| `private_pairs` | PK `(member_id, staff_or_trainer_id)` → `conversation_id` (unicidad FR-002). |
| `participants` | PK `(conversation_id, user_id)`; índice `(user_id, left_at)`. |
| `messages` | PK `id`; único `(conversation_id, seq)`; único `(conversation_id, author_id, client_message_id)`. |
| `attachments` | PK `id`; índice `(status, created_at)`. |
| `attachment_contents` | PK/FK `attachment_id`; `content bytea`. |
| `reports` | PK `id`; único `(message_id, reporter_id)`; índice `(status, created_at)`. |
| `user_blocks` | PK `id`; índice `(user_id, lifted_at)`. |
| `audit_events` | PK `id`; índices `(conversation_id, occurred_at)`, `(affected_user_id, occurred_at)`. Solo inserciones. |
| `integration_events` | PK `event_id` (idempotencia de R-05). |

La migración inicial crea el canal de avisos (`INSTITUTIONAL`) único (R-09).

Diferencias con `04-plan.md`: no hay `message_reads` (R-08) ni `announcements` (R-09); se añaden
las tablas de adjuntos, reportes, bloqueos, auditoría, proyección de usuarios e idempotencia.
