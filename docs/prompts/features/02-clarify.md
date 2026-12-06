# Clarificación de la Feature 001: Mensajería entre Socios y Personal del Gimnasio

> Entrada para `/speckit-clarify`.
>
> Este documento registra las decisiones de negocio de la feature.
>
> Su propósito es eliminar ambigüedades antes de iniciar el diseño y la implementación.
>
> No contiene decisiones técnicas, arquitectónicas ni de infraestructura.

---

# Foco de la clarificación

Las reglas de participación en conversaciones, visibilidad de mensajes, grupos, presencia, lectura, anuncios y moderación.

No abordar decisiones técnicas relacionadas con:

- Base de datos.
- APIs.
- WebSocket.
- Frameworks.
- Docker.
- Seguridad técnica.
- Estructura de código.

---

# Decisiones de negocio

> Utilizar estas respuestas como fuente de verdad.
>
> Si surge una pregunta que no está documentada aquí deberá registrarse como
> `NEEDS CLARIFICATION` y ser resuelta por el Product Owner.

| # | Pregunta | Decisión |
|---|-----------|-----------|
| D1 | ¿Quién puede iniciar conversaciones privadas? | Los socios pueden iniciar conversaciones con entrenadores y recepción. |
| D2 | ¿Puede un socio iniciar conversación con otro socio? | No. |
| D3 | ¿Puede un entrenador iniciar conversación con un socio? | Sí, siempre que exista una relación activa dentro del gimnasio. |
| D4 | ¿Puede recepción iniciar conversaciones? | Sí. |
| D5 | ¿Quién puede crear conversaciones grupales? | STAFF y ADMIN. |
| D6 | ¿Quién puede publicar anuncios institucionales? | STAFF y ADMIN exclusivamente. |
| D7 | ¿Puede un MEMBER publicar anuncios? | No. |
| D8 | ¿Los anuncios pueden ser respondidos por los usuarios? | No. Son comunicaciones unidireccionales. |
| D9 | ¿Puede un usuario eliminar mensajes enviados? | No. El historial debe mantenerse íntegro. |
| D10 | ¿Puede un usuario editar mensajes enviados? | No. |
| D11 | ¿Se conserva el historial cuando un usuario abandona un grupo? | Sí. |
| D12 | ¿Un participante puede leer mensajes anteriores al momento de ingresar a un grupo? | Sí. |
| D13 | ¿Una conversación tiene límite de participantes? | No definido actualmente. |
| D14 | ¿Puede un usuario pertenecer a varios grupos? | Sí. |
| D15 | ¿Puede un usuario abandonar un grupo voluntariamente? | Sí, excepto en grupos de anuncios institucionales. |
| D16 | ¿Puede un usuario ser expulsado de un grupo? | Sí, por STAFF o ADMIN. |
| D17 | ¿Qué ocurre cuando un usuario es expulsado? | Pierde acceso futuro a la conversación, conservando el historial permitido por las políticas del gimnasio. |
| D18 | ¿Qué significa que un mensaje esté leído? | Que el destinatario abrió la conversación después de recibido el mensaje. |
| D19 | ¿Quién puede ver estados de lectura? | Los participantes de la conversación. |
| D20 | ¿Quién puede ver si un usuario está conectado? | Los participantes de conversaciones compartidas. |
| D21 | ¿Puede un usuario ocultar su presencia? | No en esta versión. |
| D22 | ¿Se permite contenido ofensivo o inapropiado? | No. Está sujeto a moderación. |
| D23 | ¿Quién puede moderar contenido? | STAFF y ADMIN. |
| D24 | ¿Puede un moderador eliminar una conversación completa? | No. |
| D25 | ¿Puede un moderador bloquear acceso a un usuario? | Sí, siguiendo las políticas del gimnasio. |

---

# Reglas de acceso

## Conversaciones privadas

### Permitidas

- MEMBER ↔ TRAINER
- MEMBER ↔ STAFF

### No permitidas

- MEMBER ↔ MEMBER
- TRAINER ↔ TRAINER
- STAFF ↔ STAFF como funcionalidad de negocio

---

## Conversaciones grupales

Pueden existir para:

- Clases.
- Programas deportivos.
- Retos.
- Eventos del gimnasio.
- Comunicaciones institucionales.

---

# Estados de una conversación

```text
ACTIVA
ARCHIVADA
CERRADA
```

## ACTIVA

Permite intercambio normal de mensajes.

## ARCHIVADA

Permite consulta del historial.

No admite nuevos mensajes.

## CERRADA

Conversación finalizada administrativamente.

No admite actividad adicional.

---

# Estados de presencia

```text
ONLINE
OFFLINE
```

## ONLINE

Usuario conectado a la plataforma.

## OFFLINE

Usuario desconectado.

---

# Estados de lectura

```text
ENVIADO
ENTREGADO
LEIDO
```

## ENVIADO

El mensaje fue registrado.

## ENTREGADO

El mensaje está disponible para el destinatario.

## LEIDO

El destinatario abrió la conversación posteriormente.

---

# Criterios de negocio para moderación

## CM-001

Todo contenido reportado puede ser revisado por STAFF o ADMIN.

## CM-002

La moderación debe registrar:

- Usuario afectado.
- Fecha.
- Motivo.
- Responsable de la acción.

## CM-003

Las acciones de moderación deben ser auditables.

---

# Preguntas resueltas

### PR-001

¿Los mensajes se eliminan automáticamente?

**Respuesta:** No.

---

### PR-002

¿Los anuncios pueden ser creados por entrenadores?

**Respuesta:** No. Solo STAFF y ADMIN.

---

### PR-003

¿Los usuarios pueden conversar entre sí libremente?

**Respuesta:** No. Deben respetarse las relaciones definidas por el negocio.

---

# Pendientes de definición

## NEEDS CLARIFICATION-001

¿Cuál es el tiempo mínimo de conservación del historial de mensajes?

---

## NEEDS CLARIFICATION-002

¿Los administradores pueden visualizar cualquier conversación o únicamente aquellas reportadas?

---

## NEEDS CLARIFICATION-003

¿Los grupos asociados a una clase se crean automáticamente cuando un socio se inscribe?

---

## NEEDS CLARIFICATION-004

¿Se permiten archivos adjuntos en los mensajes?

---

## NEEDS CLARIFICATION-005

¿Existe un tamaño máximo permitido para los mensajes?

---

# Aprobación

Este documento representa las decisiones de negocio vigentes para la Feature 001 y debe utilizarse como referencia durante el plan, desarrollo, validación y pruebas de aceptación.