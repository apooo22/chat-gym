# Quickstart: validar la Feature 001 de punta a punta

**Feature**: 001-mensajeria-tiempo-real | **Plan**: [plan.md](plan.md)

Guía para comprobar, una vez implementada, que la feature funciona. No contiene código de
implementación. Contratos: [gymchat-api.yaml](contracts/gymchat-api.yaml) y
[gymchat-realtime.yaml](contracts/gymchat-realtime.yaml). Modelo: [data-model.md](data-model.md).

## Requisitos previos

- JDK 25 y Docker (con Docker Compose). Maven no hace falta: se usa `./mvnw`.
- Node.js solo para Spectral (`npx @stoplight/spectral-cli`).

## 1. Calidad completa (lo mismo que CI)

```bash
npx @stoplight/spectral-cli lint gymchat-contracts/src/main/resources/api/*.yaml
./mvnw clean verify
```

Esperado: Spectral sin errores; build en verde con unitarios, integración (Testcontainers +
PostgreSQL 16), ArchUnit, JaCoCo (≥ 90 % domain/application, ≥ 80 % global), Enforcer, Spotless y
Checkstyle.

Opcionales en cada PR a `main`:

```bash
./mvnw -Pmutation verify    # PIT en gymchat-domain, ≥ 75 %
./mvnw -Psecurity verify    # OWASP Dependency-Check, falla con CVSS ≥ 7
```

## 2. Levantar en local

```bash
docker compose --profile auth up -d   # app + PostgreSQL 16 + Keycloak de desarrollo
curl -s localhost:8080/actuator/health/readiness   # {"status":"UP"}
```

El realm de desarrollo trae los usuarios `socio1`, `socio2` (MEMBER), `coach1` (TRAINER),
`recepcion1` (STAFF), `admin1` (ADMIN) y el cliente `gym-system` con el scope
`gymchat.integration`. Obtener tokens con el flujo *password* (solo desarrollo) o *client
credentials* para `gym-system`.

## 3. Escenarios de validación

Cada escenario indica la historia y lo esperado. Los payloads siguen los contratos.

| # | Escenario | Esperado |
|---|---|---|
| 1 | `gym-system` sincroniza los 5 usuarios (`PUT /integrations/users/{id}`) y la relación `coach1`–`socio1`. | 204; todos aparecen como participantes del canal de avisos. |
| 2 | US1: `socio1` llama a `POST /conversations/private` con `coach1`; repite la llamada. | 201 y luego 200 con el mismo `id`. |
| 3 | US1: `socio1` intenta una privada con `socio2`. | 4xx `/problems/pair-not-allowed`. |
| 4 | US1: `coach1` intenta una privada con `socio2` (sin relación). | 4xx `/problems/pair-not-allowed`. |
| 5 | US2: `socio1` y `coach1` conectados por STOMP; `socio1` envía a `/app/conversations/{id}/messages`. | `coach1` recibe `MESSAGE_CREATED` en `/user/queue/events` en < 300 ms. |
| 6 | US2: reenviar el mismo `clientMessageId`. | No se crea otro mensaje. |
| 7 | US3: `coach1` desconectado recibe 3 mensajes; al volver lista conversaciones. | `unreadCount = 3`; tras `read`, 0, y `socio1` recibe `RECEIPT_UPDATED` (LEIDO). |
| 8 | US4: `gym-system` envía `ENROLLED` de `socio1` y `socio2` a la clase `yoga-lunes`. | Se crea un único grupo CLASS con ambos; `CANCELLED` de `socio2` lo retira y conserva su historial previo. |
| 9 | US4: `socio1` intenta `POST /groups`. | 403 `/problems/forbidden`. |
| 10 | US5: `recepcion1` publica en `POST /announcements`; `socio1` intenta publicar. | 201 visible para todos; 403 para el socio. |
| 11 | US6: `coach1` cierra su sesión STOMP. | `socio1` recibe `PRESENCE_CHANGED` OFFLINE en < 5 s. |
| 12 | US7: `socio2` reporta un mensaje; `recepcion1` lo revisa con `HIDDEN`. | Los participantes reciben `MESSAGE_HIDDEN`; el historial no muestra el texto; hay auditoría con motivo. |
| 13 | US7: `recepcion1` bloquea a `socio2` hasta mañana. | `socio2` puede leer, pero enviar devuelve `/problems/user-blocked`. |
| 14 | FR-024: `recepcion1` archiva la privada; `socio1` envía. | `/problems/conversation-archived`; `recepcion1` intenta cerrar → 403; `admin1` cierra → 200. |
| 15 | FR-028: subir un PNG de 6 MB y un PDF de 2 MB. | PNG rechazado (`/problems/attachment-invalid`); PDF aceptado y descargable solo por participantes. |
| 16 | FR-017: `admin1` lee una conversación ajena. | 200 en solo lectura; evento de auditoría de acceso; no cambia estados de lectura. |
| 17 | Privacidad: revisar los logs de la app tras los escenarios. | JSON con `correlationId`; ningún texto de mensaje ni dato personal. |

## 4. Imagen

```bash
./mvnw -Pdocker package
docker run --rm gymchat:local id -u   # distinto de 0 (no-root)
```

El contenedor arranca con variables de entorno (sin secretos en el repo) y su `HEALTHCHECK` pasa a
`healthy`.
