# Tareas de la Feature 001: Mensajería entre Socios y Personal del Gimnasio

> Entrada para `/speckit-tasks`.
>
> Este documento define el backlog ejecutable de la feature.
>
> Las tareas deben implementarse siguiendo los principios definidos en la Constitución GymChat.
>
> Cada fase finaliza con un checkpoint verificable.

---

# Organización

Fases:

```text
Setup
→ Fundacional
→ US1 Mensajería Privada (MVP)
→ US2 Historial de Conversaciones
→ US3 Estado de Lectura y Presencia
→ US4 Chats Grupales y Anuncios
→ Pulido
```

Formato:

```text
- [ ] Txxx [P] [USx] Descripción
```

Donde:

- `[P]` = paralelizable
- `[USx]` = historia de usuario asociada

---

# Setup

## Proyecto base

- [ ] T001 Crear estructura Maven multi-módulo definida en la constitución.
- [ ] T002 Configurar Maven Wrapper.
- [ ] T003 Configurar Parent POM con dependencyManagement y pluginManagement.
- [ ] T004 Configurar Enforcer Plugin.
- [ ] T005 Configurar Spotless.
- [ ] T006 Configurar Checkstyle.
- [ ] T007 Configurar JaCoCo.
- [ ] T008 Configurar ArchUnit.
- [ ] T009 Configurar perfiles Maven mutation, security y docker.

## Contratos

- [ ] T010 Crear módulo gymchat-contracts.
- [ ] T011 Configurar OpenAPI Generator.
- [ ] T012 Configurar validación Spectral.
- [ ] T013 Configurar AsyncAPI para mensajería en tiempo real.

### Checkpoint Setup

- [ ] TCP-001 ./mvnw clean verify ejecuta correctamente.

---

# Fundacional

## Dominio

- [ ] T014 Crear aggregate Conversation.
- [ ] T015 Crear aggregate Message.
- [ ] T016 Crear aggregate Participant.
- [ ] T017 Crear Value Object ConversationId.
- [ ] T018 Crear Value Object MessageId.
- [ ] T019 Crear eventos de dominio iniciales.

## Application

- [ ] T020 Crear puertos de entrada.
- [ ] T021 Crear puertos de salida.
- [ ] T022 Configurar casos de uso base.

## Persistencia

- [ ] T023 Configurar PostgreSQL.
- [ ] T024 Configurar Flyway.
- [ ] T025 Crear migración inicial.

### Checkpoint Fundacional

- [ ] TCP-002 Dominio compilando sin dependencias de Spring.
- [ ] TCP-003 ArchUnit en verde.

---

# US1 - Mensajería Privada (MVP)

## Historia

Como socio

Quiero comunicarme con entrenadores y personal autorizado

Para resolver dudas y recibir asistencia.

---

## Contratos

- [ ] T026 [US1] Definir contrato de creación de conversación.
- [ ] T027 [US1] Definir contrato de envío de mensaje.
- [ ] T028 [US1] Definir eventos AsyncAPI de mensajería.

---

## Tests primero (TDD)

- [ ] T029 [US1] Crear tests de contrato.
- [ ] T030 [US1] Crear tests de integración.
- [ ] T031 [US1] Crear tests de dominio.
- [ ] T032 [US1] Validar ciclo Red.

---

## Implementación

- [ ] T033 [US1] Implementar CreateConversationUseCase.
- [ ] T034 [US1] Implementar SendMessageUseCase.
- [ ] T035 [US1] Implementar ConversationRepository.
- [ ] T036 [US1] Implementar adaptador REST.
- [ ] T037 [US1] Implementar adaptador WebSocket.
- [ ] T038 [US1] Implementar persistencia.

---

## Validación

- [ ] T039 [US1] Verificar envío entre socio y entrenador.
- [ ] T040 [US1] Verificar envío entre socio y recepción.

### Checkpoint US1

- [ ] TCP-004 Envío y recepción funcionando en tiempo real.

---

# US2 - Historial de Conversaciones

## Historia

Como participante

Quiero consultar conversaciones anteriores

Para recuperar información previamente intercambiada.

---

## TDD

- [ ] T041 [US2] Crear tests de contrato.
- [ ] T042 [US2] Crear tests de integración.
- [ ] T043 [US2] Crear tests de dominio.

---

## Implementación

- [ ] T044 [US2] Implementar GetConversationUseCase.
- [ ] T045 [US2] Implementar paginación por cursor.
- [ ] T046 [US2] Implementar consulta de historial.
- [ ] T047 [US2] Implementar mapeos MapStruct.

---

## Validación

- [ ] T048 [US2] Verificar persistencia de mensajes.
- [ ] T049 [US2] Verificar recuperación de historial.

### Checkpoint US2

- [ ] TCP-005 Historial consultable correctamente.

---

# US3 - Estado de Lectura y Presencia

## Historia

Como usuario

Quiero saber si mis mensajes fueron leídos

Para conocer el estado de mis conversaciones.

---

## TDD

- [ ] T050 [US3] Crear pruebas de estado leído.
- [ ] T051 [US3] Crear pruebas de presencia.

---

## Implementación

- [ ] T052 [US3] Implementar MarkMessageAsReadUseCase.
- [ ] T053 [US3] Implementar PresenceTrackingUseCase.
- [ ] T054 [US3] Publicar eventos de presencia.
- [ ] T055 [US3] Publicar eventos de lectura.

---

## Validación

- [ ] T056 [US3] Verificar estados ENVIADO.
- [ ] T057 [US3] Verificar estados ENTREGADO.
- [ ] T058 [US3] Verificar estados LEÍDO.
- [ ] T059 [US3] Verificar ONLINE/OFFLINE.

### Checkpoint US3

- [ ] TCP-006 Estados sincronizados entre participantes.

---

# US4 - Chats Grupales y Anuncios

## Historia

Como STAFF o ADMIN

Quiero crear grupos y anuncios

Para comunicar información a múltiples usuarios.

---

## TDD

- [ ] T060 [US4] Crear pruebas de grupos.
- [ ] T061 [US4] Crear pruebas de anuncios.
- [ ] T062 [US4] Crear pruebas de autorización.

---

## Implementación

- [ ] T063 [US4] Implementar CreateGroupConversationUseCase.
- [ ] T064 [US4] Implementar JoinGroupUseCase.
- [ ] T065 [US4] Implementar PublishAnnouncementUseCase.
- [ ] T066 [US4] Implementar validación de roles.
- [ ] T067 [US4] Implementar moderación básica.

---

## Validación

- [ ] T068 [US4] Verificar creación de grupos.
- [ ] T069 [US4] Verificar anuncios institucionales.
- [ ] T070 [US4] Verificar restricciones MEMBER.

### Checkpoint US4

- [ ] TCP-007 Gestión de grupos funcional.

---

# Pulido

## Calidad

- [ ] T071 Ejecutar pruebas de integración completas.
- [ ] T072 Ejecutar pruebas de contrato.
- [ ] T073 Ejecutar mutation testing.
- [ ] T074 Alcanzar cobertura mínima requerida.

## Seguridad

- [ ] T075 Ejecutar OWASP Dependency Check.
- [ ] T076 Escanear imagen Docker con Trivy.

## Observabilidad

- [ ] T077 Configurar métricas Micrometer.
- [ ] T078 Configurar OpenTelemetry.
- [ ] T079 Configurar logs estructurados.

## Docker

- [ ] T080 Crear Dockerfile multi-stage.
- [ ] T081 Crear docker-compose para desarrollo local.

## Documentación

- [ ] T082 Actualizar Spec.
- [ ] T083 Actualizar Clarify.
- [ ] T084 Actualizar Checklist.

---

# Definition of Done

- [ ] Contrato validado.
- [ ] Tests escritos primero.
- [ ] Cobertura requerida alcanzada.
- [ ] ArchUnit en verde.
- [ ] Spotless en verde.
- [ ] Checkstyle en verde.
- [ ] JaCoCo en verde.
- [ ] Docker build exitoso.
- [ ] ./mvnw clean verify exitoso.
- [ ] Feature demostrable end-to-end.