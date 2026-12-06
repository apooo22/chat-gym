# Prompt – Plan técnico de la Feature 001: Mensajería entre Socios y Personal del Gimnasio

> Entrada para `/speckit-plan`.
>
> Genera el plan técnico utilizando como entrada:
>
> - 01-specify.md
> - 02-clarify.md
> - constitution.md
>
> En este documento sí se describen decisiones técnicas y arquitectura.
>
> El comportamiento funcional ya fue definido en la especificación y no debe ser modificado aquí.

---

# Constitution Check

## Principio I - API First

✅ Todos los endpoints REST serán definidos en OpenAPI 3.1 antes de implementar código.

✅ Todos los eventos WebSocket serán definidos en AsyncAPI 3.0 antes de implementar código.

✅ El código generado se obtendrá mediante openapi-generator-maven-plugin.

---

## Principio II - Test First

✅ Los tests se crearán antes de la implementación.

✅ Se seguirá estrictamente el ciclo:

```text
Red → Green → Refactor
```

---

## Principio III - Arquitectura Hexagonal

✅ El dominio permanecerá independiente de Spring, JPA y Jackson.

✅ Los adaptadores dependerán únicamente de application.

---

## Principio IV - Maven

✅ Se utilizará Maven Wrapper.

✅ Las versiones estarán centralizadas.

✅ Toda validación se ejecutará mediante:

```bash
./mvnw clean verify
```

---

# Stack Tecnológico

## Backend

- Java 25 (LTS)
- Spring Boot 4.x
- Spring Framework 7

## Módulos Spring

- Spring Web MVC
- Spring WebSocket STOMP
- Spring Security
- Spring Validation
- Spring Data JPA
- Spring Boot Actuator

## Base de Datos

- PostgreSQL 16

## Migraciones

- Flyway

Configuración:

```text
ddl-auto=validate
```

Nunca:

```text
ddl-auto=update
```

## Contratos

### REST

```text
OpenAPI 3.1
```

### Tiempo Real

```text
AsyncAPI 3.0
```

### Validación

```text
Spectral
```

## Generación de Código

```text
openapi-generator-maven-plugin
```

Parámetros:

```text
interfaceOnly=true
useJakartaEe=true
useBeanValidation=true
```

## Calidad

- JUnit Jupiter
- AssertJ
- Mockito
- ArchUnit
- JaCoCo
- PIT Mutation Testing
- Spotless
- Checkstyle

## Contenerización

- Docker
- Docker Compose

---

# Arquitectura

## Estilo Arquitectónico

Arquitectura Hexagonal (Ports & Adapters).

El sistema se desplegará como:

```text
Monolito Modular
```

según el Principio VIII de la constitución.

---

# Estructura Maven

```text
gymchat-parent
│
├── gymchat-contracts
│
├── gymchat-domain
│
├── gymchat-application
│
├── gymchat-adapter-in-rest
│
├── gymchat-adapter-in-websocket
│
├── gymchat-adapter-out-persistence
│
├── gymchat-adapter-out-notification
│
└── gymchat-bootstrap
```

---

# Diseño del Dominio

## Aggregates identificados

### Conversation

Responsable de:

- Participantes
- Estado de conversación
- Restricciones de acceso

### Message

Responsable de:

- Contenido
- Estado de lectura
- Fecha de envío

### Participant

Responsable de:

- Identidad del participante
- Rol dentro del gimnasio

---

# Value Objects

## ConversationId

Identificador único de conversación.

## MessageId

Identificador único de mensaje.

## UserId

Identificador único de usuario.

## MessageContent

Contenido validado del mensaje.

---

# Domain Events

## ConversationCreatedEvent

Emitido cuando una conversación es creada.

## MessageSentEvent

Emitido cuando un participante envía un mensaje.

## MessageReadEvent

Emitido cuando un mensaje cambia a estado leído.

## ParticipantJoinedEvent

Emitido cuando un usuario es agregado.

## ParticipantRemovedEvent

Emitido cuando un usuario es removido.

---

# Casos de Uso

## Crear Conversación

Actor principal:

```text
MEMBER
TRAINER
STAFF
```

Resultado:

Creación de una conversación válida.

---

## Enviar Mensaje

Actor principal:

```text
Participante
```

Resultado:

Mensaje registrado y distribuido.

---

## Consultar Conversaciones

Actor principal:

```text
Usuario autenticado
```

Resultado:

Listado de conversaciones visibles.

---

## Consultar Historial

Actor principal:

```text
Participante
```

Resultado:

Mensajes históricos disponibles.

---

## Marcar Mensaje como Leído

Actor principal:

```text
Participante
```

Resultado:

Actualización del estado de lectura.

---

## Crear Anuncio

Actor principal:

```text
STAFF
ADMIN
```

Resultado:

Anuncio visible para destinatarios autorizados.

---

# Adaptadores de Entrada

## REST

Responsabilidades:

- Consulta de conversaciones
- Consulta de historial
- Gestión de grupos
- Gestión de anuncios

Módulo:

```text
gymchat-adapter-in-rest
```

---

## WebSocket

Responsabilidades:

- Envío de mensajes
- Recepción de mensajes
- Actualización de presencia
- Confirmación de lectura

Módulo:

```text
gymchat-adapter-in-websocket
```

---

# Adaptadores de Salida

## Persistencia

Tecnologías:

- PostgreSQL 16
- Spring Data JPA
- Flyway

Módulo:

```text
gymchat-adapter-out-persistence
```

---

## Notificaciones

Responsabilidades:

- Push notifications
- Email notifications

Módulo:

```text
gymchat-adapter-out-notification
```

---

# Modelo de Persistencia

## Tablas previstas

### conversations

Información general de conversaciones.

### participants

Participantes asociados.

### messages

Mensajes persistidos.

### message_reads

Estado de lectura por usuario.

### announcements

Anuncios institucionales.

---

# Estrategia de Testing

## Pruebas de Contrato

Validación contra:

```text
OpenAPI
AsyncAPI
```

---

## Unit Testing

Herramientas:

- JUnit
- AssertJ
- Mockito

Objetivo:

```text
≥ 90%
```

en:

- gymchat-domain
- gymchat-application

---

## Integration Testing

Herramientas:

- Testcontainers
- PostgreSQL 16

Patrón:

```text
*IT.java
```

---

## Mutation Testing

Herramienta:

```text
PIT
```

Objetivo:

```text
≥ 75%
```

---

# Seguridad

## Autenticación

```text
OAuth2 / OIDC
JWT
```

## Autorización

Validación por:

- Rol
- Participación en conversación

---

# Observabilidad

## Logs

Formato:

```text
JSON estructurado
```

Incluye:

- correlation-id

No incluye:

- contenido de mensajes
- datos personales

---

## Métricas

Micrometer

---

## Trazabilidad

OpenTelemetry

---

# Docker

## Desarrollo Local

```bash
docker compose up -d
```

Servicios:

- gymchat
- postgresql

---

## Imagen Productiva

Características:

- Multi-stage build
- Usuario no-root
- Healthcheck Actuator
- Layers Spring Boot

---

# Riesgos Técnicos

## RT-001

Alta concurrencia de conexiones WebSocket.

Mitigación:

Pruebas de carga tempranas.

---

## RT-002

Crecimiento del historial de mensajes.

Mitigación:

Paginación mediante cursor.

---

## RT-003

Acceso indebido a conversaciones.

Mitigación:

Validaciones de autorización en todos los casos de uso.

---

# Definition of Done

La feature se considera terminada cuando:

- Contratos OpenAPI y AsyncAPI aprobados.
- Tests creados antes de implementar.
- Tests unitarios en verde.
- Tests integración en verde.
- ArchUnit en verde.
- JaCoCo en verde.
- PIT en verde.
- Spotless en verde.
- Checkstyle en verde.
- Docker Image construida.
- ./mvnw clean verify exitoso.
- Documentación actualizada.