<!--
Sync Impact Report
==================
Version change: (plantilla sin ratificar) → 1.0.0
Bump rationale: primera ratificación; todos los placeholders se sustituyen por contenido concreto.

Modified principles (placeholder → título definitivo):
  - [PRINCIPLE_1_NAME] → I. API-First (NO NEGOCIABLE)
  - [PRINCIPLE_2_NAME] → II. Test-First / TDD (NO NEGOCIABLE)
  - [PRINCIPLE_3_NAME] → III. Arquitectura Hexagonal con módulos Maven (NO NEGOCIABLE)
  - [PRINCIPLE_4_NAME] → IV. Stack tecnológico y gestión con Maven
  - [PRINCIPLE_5_NAME] → V. Contenerización con Docker

Added sections:
  - Principios VI. Seguridad y privacidad, VII. Observabilidad y rendimiento, VIII. Simplicidad
    (la plantilla traía 5 principios; el proyecto define 8)
  - Contexto del producto y restricciones de dominio (SECTION_2)
  - Flujo de desarrollo y puertas de calidad (SECTION_3), incluida la Definición de Hecho

Removed sections: ninguna.

Templates (no modificados por este comando; leen la constitución en tiempo de ejecución):
  - .specify/templates/plan-template.md: su "Constitution Check" debe evaluar los principios I–VIII
  - .specify/templates/spec-template.md, tasks-template.md: sin cambios requeridos

Follow-up TODOs: ninguno bloqueante.
  - Nota: openapi-generator no genera código desde AsyncAPI; la herramienta de validación/generación
    de los payloads STOMP (AsyncAPI) se decide y justifica en el primer plan (Principio IV).

Este informe es material temporal de revisión: eliminarlo antes de hacer commit.
-->

# GymChat Constitution

GymChat es un sistema de mensajería en tiempo real para un gimnasio: socios, entrenadores,
recepción y administración. Esta constitución define los principios innegociables y verificables
que rigen su diseño, construcción, prueba y despliegue.

## Core Principles

### I. API-First (NO NEGOCIABLE)

- Todo contrato se diseña ANTES del código: OpenAPI 3.1 para REST y AsyncAPI 3.0 para
  WebSocket/STOMP. Ambos viven en el módulo Maven `gymchat-contracts`, en
  `src/main/resources/api`.
- Las interfaces y DTOs REST se generan en la fase `generate-sources` con
  `openapi-generator-maven-plugin` usando `interfaceOnly=true`, `useJakartaEe=true` y
  `useBeanValidation=true`.
- El código generado vive exclusivamente en `target/generated-sources`; NUNCA se versiona en git
  ni se edita a mano.
- Ningún endpoint REST ni destino STOMP existe si no está declarado en el contrato. Un controller
  o handler sin operación correspondiente en el contrato es un defecto.
- Los cambios incompatibles exigen una nueva versión de la API en la ruta (`/api/v1`, `/api/v2`)
  y una nota de migración publicada junto al contrato.
- Todas las respuestas de error usan RFC 9457 (Problem Details, `application/problem+json`).
- Los contratos se validan con Spectral en CI ANTES de ejecutar `./mvnw clean verify`; un lint
  con errores bloquea el pipeline.

**Rationale**: el contrato es el acuerdo entre clientes móviles/web y el backend. Diseñarlo
primero permite trabajar en paralelo, generar código consistente y detectar rupturas antes de que
lleguen a producción. Generar en lugar de escribir a mano elimina la deriva entre documentación
e implementación.

### II. Test-First / TDD (NO NEGOCIABLE)

- El ciclo Red → Green → Refactor es obligatorio: los tests se escriben, se revisan y DEBEN
  fallar antes de escribir la implementación.
- Orden de escritura de tests: 1) contrato, 2) integración, 3) dominio/unitarios,
  4) implementación.
- Separación en Maven:
  - `maven-surefire-plugin` ejecuta los tests unitarios (`*Test.java`) en la fase `test`.
  - `maven-failsafe-plugin` ejecuta los tests de integración y contrato (`*IT.java`) en
    `integration-test`/`verify`, con Testcontainers y PostgreSQL 16 real. H2 y cualquier base
    de datos embebida están PROHIBIDOS.
- Herramientas: JUnit Jupiter, AssertJ, Mockito, Testcontainers, ArchUnit y pruebas de contrato
  contra el OpenAPI.
- Cobertura con `jacoco-maven-plugin` (el goal `check` rompe el build):
  ≥ 90 % en `gymchat-domain` y `gymchat-application`; ≥ 80 % global medido con
  `report-aggregate`.
- Mutation testing con `pitest-maven` sobre `gymchat-domain`, umbral ≥ 75 %, en el perfil
  `-Pmutation`.
- Un PR sin evidencia en el historial de commits de tests que fallaron primero se rechaza.

**Rationale**: un chat en tiempo real tiene reglas sutiles (permisos por conversación, estado de
lectura, orden de mensajes). Escribir los tests primero fija el comportamiento esperado, y usar
PostgreSQL real evita falsos positivos por diferencias de dialecto. Los umbrales de cobertura y
mutación hacen la calidad medible en lugar de opinable.

### III. Arquitectura Hexagonal con módulos Maven (NO NEGOCIABLE)

Proyecto multi-módulo; las dependencias solo apuntan hacia el dominio:

```text
gymchat-parent (pom, packaging=pom)
├── gymchat-contracts                 → OpenAPI/AsyncAPI + código generado
├── gymchat-domain                    → Java puro: entidades, value objects, agregados
│                                       (Conversation, Message, Participant), eventos de dominio
├── gymchat-application               → casos de uso, puertos in/out  (depende de: domain)
├── gymchat-adapter-in-rest           → controllers REST (depende de: application, contracts)
├── gymchat-adapter-in-websocket      → handlers STOMP (depende de: application, contracts)
├── gymchat-adapter-out-persistence   → Spring Data JPA + Flyway (depende de: application)
├── gymchat-adapter-out-notification  → push/email (depende de: application)
└── gymchat-bootstrap                 → @SpringBootApplication, config y wiring; único módulo
                                        con spring-boot-maven-plugin y artefacto ejecutable
```

- `gymchat-domain` y `gymchat-application` NO dependen de Spring, JPA ni Jackson. Se garantiza
  con `maven-enforcer-plugin`, regla `bannedDependencies` sobre `org.springframework*`,
  `jakarta.persistence*` y `com.fasterxml.jackson*`.
- Ningún adaptador depende de otro adaptador.
- `gymchat-bootstrap` es el único módulo que declara `spring-boot-maven-plugin` y produce el
  artefacto ejecutable.
- Las entidades JPA son distintas de las de dominio; se mapean con MapStruct, configurado como
  annotation processor en `maven-compiler-plugin`.
- ArchUnit valida las reglas de capas, dependencias y convenciones de nombres en cada build.

**Rationale**: aislar el dominio de frameworks permite probarlo rápido y en aislamiento, y
cambiar infraestructura (transporte, persistencia, notificaciones) sin tocar las reglas de
negocio. Las fronteras de módulo y el Enforcer convierten la arquitectura en algo que el
compilador verifica, no en una convención que se erosiona.

### IV. Stack tecnológico y gestión con Maven

- Java 25 (LTS) con `maven.compiler.release=25`; se usan records, sealed interfaces, pattern
  matching y virtual threads donde aporten claridad o escalabilidad.
- Spring Boot 4.x (Spring Framework 7): Web MVC, WebSocket/STOMP, Security, Data JPA,
  Validation y Actuator.
- PostgreSQL 16; las migraciones se hacen exclusivamente con Flyway. `ddl-auto=update` (o
  cualquier generación automática de esquema) está PROHIBIDO.
- Maven Wrapper (`mvnw`, `.mvn/`) es obligatorio y está versionado; nadie depende del Maven
  instalado localmente.
- POM padre:
  - Importa el BOM `spring-boot-dependencies` en `<dependencyManagement>`.
  - Todas las versiones se centralizan en `<properties>`, `<dependencyManagement>` y
    `<pluginManagement>`; los módulos hijos NO declaran versiones.
  - `maven-enforcer-plugin` aplica `requireJavaVersion [25,)`, `requireMavenVersion [3.9,)`,
    `dependencyConvergence`, `banDuplicatePomDependencyVersions` y `requireReleaseDeps` en
    releases.
- Estilo con `spotless-maven-plugin` (formato) y `maven-checkstyle-plugin`; cualquier violación
  rompe el build.
- Comando único de calidad: `./mvnw clean verify` (compila, genera desde contratos, ejecuta
  unitarios, integración, ArchUnit, JaCoCo, Enforcer y estilo).
- Perfiles Maven: `-Pmutation` (PIT), `-Psecurity` (OWASP Dependency-Check), `-Pdocker`.
- Toda nueva dependencia o plugin requiere justificación escrita en el plan de la feature.

**Rationale**: un stack fijado y builds reproducibles eliminan el "en mi máquina funciona". La
centralización de versiones y la convergencia de dependencias evitan conflictos de classpath; un
solo comando de calidad hace que local y CI ejecuten exactamente las mismas verificaciones.

### V. Contenerización con Docker

- Dockerfile multi-stage:
  - Etapa build con JDK 25: copia primero `mvnw`, `.mvn/` y los `pom.xml`, ejecuta
    `./mvnw -B dependency:go-offline` para cachear dependencias y luego compila con
    `./mvnw -B -DskipTests package -pl gymchat-bootstrap -am` (los tests ya corrieron en CI con
    `verify`).
  - Etapa runtime con JRE 25 mínima, usuario no-root, `HEALTHCHECK` sobre Actuator y extracción
    en capas del jar de Spring Boot (`-Djarmode=tools extract --layers`).
- Alternativa permitida: `./mvnw spring-boot:build-image` (Buildpacks). Se elige UNO de los dos
  métodos; mezclarlos está prohibido.
- `docker compose` levanta app + PostgreSQL 16 para desarrollo local con un solo comando.
- Configuración por variables de entorno (12-Factor); cero secretos en el repositorio.
- La misma imagen (mismo digest) se promueve entre ambientes: dev → staging → prod.

**Rationale**: imágenes pequeñas, en capas y sin root reducen superficie de ataque y tiempo de
despliegue. Promover un único artefacto inmutable garantiza que lo probado es lo desplegado.

### VI. Seguridad y privacidad

- Autenticación OAuth2/OIDC con JWT. Autorización por rol (MEMBER, TRAINER, STAFF, ADMIN) y por
  pertenencia a la conversación: un usuario solo lee y escribe en conversaciones donde participa.
- TLS obligatorio en todo tráfico externo; el WebSocket se autentica en el handshake y cada
  suscripción STOMP verifica pertenencia a la conversación.
- Los datos personales y de salud de los socios se tratan conforme a la Ley 1581 de 2012
  (Habeas Data, Colombia): consentimiento explícito, derecho de supresión y minimización de datos.
- Validación de entrada en cada borde, rate limiting por usuario y sanitización del contenido de
  los mensajes.
- `dependency-check-maven` (perfil `-Psecurity`) falla con CVSS ≥ 7; la imagen Docker se escanea
  con Trivy antes de promoverse.

**Rationale**: las conversaciones entre socios y entrenadores pueden contener información de
salud y datos personales protegidos por la ley colombiana. Un fallo de autorización expone a
personas reales; por eso el control de acceso se verifica en cada operación y no solo al conectar.

### VII. Observabilidad y rendimiento

- Logs estructurados en JSON con `correlation-id` propagado en REST y WebSocket. NUNCA se
  registra el contenido de los mensajes ni datos personales.
- Métricas con Micrometer, trazas con OpenTelemetry y health checks (liveness/readiness) vía
  Actuator.
- Objetivos medibles:
  - Entrega de mensajes p95 < 300 ms.
  - 1.000 conexiones WebSocket concurrentes por instancia.
  - Historial paginado por cursor; la paginación por offset está prohibida.

**Rationale**: la mensajería en tiempo real se percibe rota si es lenta. Objetivos numéricos y
telemetría permiten detectar regresiones; excluir contenido y datos personales de los logs
mantiene la observabilidad compatible con el Principio VI.

### VIII. Simplicidad

- YAGNI: monolito modular desplegado como un único artefacto (`gymchat-bootstrap`).
- No se agregan microservicios, brokers (Kafka, RabbitMQ), cachés ni módulos Maven nuevos sin una
  necesidad medida y documentada.
- Toda complejidad adicional se justifica en la sección "Complexity Tracking" del plan, indicando
  la alternativa más simple que se descartó y por qué.

**Rationale**: el volumen de un gimnasio no justifica de entrada infraestructura distribuida. La
arquitectura hexagonal ya permite extraer piezas cuando una métrica lo exija; hasta entonces cada
componente extra es costo operativo sin beneficio.

## Contexto del producto y restricciones de dominio

- **Conversaciones**: chat 1:1 (socio ↔ entrenador, socio ↔ recepción) y chats grupales (clases,
  retos, avisos del gimnasio).
- **Capacidades núcleo**: mensajes en tiempo real, historial persistente, estado de lectura y
  presencia (online/offline).
- **Roles**: `MEMBER`, `TRAINER`, `STAFF`, `ADMIN`. La moderación (ocultar/eliminar mensajes,
  gestionar participantes) y la publicación de anuncios están reservadas a `STAFF` y `ADMIN`;
  esta regla se verifica en el dominio/aplicación y se cubre con tests.
- **Agregados de dominio**: `Conversation`, `Message`, `Participant`, con eventos de dominio para
  los cambios relevantes (mensaje enviado, mensaje leído, participante añadido/removido).

## Flujo de desarrollo y puertas de calidad

- Flujo Spec Kit: `/speckit-specify` → `/speckit-clarify` → `/speckit-plan` (con Constitution
  Check) → `/speckit-tasks` → `/speckit-implement`.
- Pipeline de CI, en orden: lint de contratos con Spectral → `./mvnw clean verify` →
  construcción de imagen Docker → escaneo Trivy. Los perfiles `-Pmutation` y `-Psecurity` se
  ejecutan al menos en cada PR hacia `main` y en releases.
- Todo PR requiere revisión que confirme el cumplimiento de los principios I–VIII.
- **Definición de Hecho**: una tarea o feature está terminada solo cuando:
  1. El contrato (OpenAPI/AsyncAPI) está actualizado y validado con Spectral.
  2. Los tests se escribieron primero (evidencia en commits) y están en verde.
  3. `./mvnw clean verify` es exitoso: ArchUnit, JaCoCo, Enforcer, Spotless y Checkstyle en verde.
  4. La imagen Docker se construye correctamente.
  5. La documentación (contratos, notas de migración, README) está actualizada.

## Governance

- Esta constitución prevalece sobre cualquier otra práctica, guía o documento del proyecto. En
  caso de conflicto, gana la constitución hasta que se enmiende.
- Cada `/speckit-plan` incluye una sección "Constitution Check" que verifica explícitamente los
  principios I–VIII; cualquier desviación se registra en "Complexity Tracking" con justificación,
  o el plan no se aprueba.
- **Enmiendas**: se proponen mediante PR que incluya justificación, análisis de impacto sobre
  código y plantillas, y plan de migración. Requieren aprobación de al menos un responsable
  técnico del proyecto.
- **Versionado** (MAJOR.MINOR.PATCH):
  - MAJOR: eliminación o redefinición incompatible de un principio o regla de gobernanza.
  - MINOR: nuevo principio o sección, o ampliación material de una guía existente.
  - PATCH: aclaraciones, redacción y correcciones sin cambio semántico.
- **Revisión de cumplimiento**: cada PR y cada revisión de código verifican el cumplimiento; las
  puertas automáticas (Spectral, Enforcer, ArchUnit, JaCoCo, PIT, Dependency-Check, Trivy) son la
  evidencia objetiva. La constitución se revisa al menos una vez por trimestre.

**Version**: 1.0.0 | **Ratified**: 2026-12-05 | **Last Amended**: 2026-12-05
