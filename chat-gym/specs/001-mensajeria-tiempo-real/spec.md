# Feature Specification: Mensajería entre Socios y Personal del Gimnasio

**Feature Branch**: `001-mensajeria-tiempo-real`

**Created**: 2026-12-05

**Status**: Ready for planning

**Input**: User description: "Especificación de la Feature 001: Mensajería entre Socios y Personal del
Gimnasio (mensajeria-tiempo-real)", tomada de `docs/prompts/features/01-specify.md`.

## Contexto de negocio

Los gimnasios necesitan un canal único entre socios y personal para resolver dudas, coordinar
entrenamientos, gestionar solicitudes y difundir avisos. Hoy esa comunicación ocurre por
aplicaciones externas, llamadas y mensajes dispersos, sin seguimiento ni trazabilidad. GymChat
ofrece conversaciones privadas y grupales con historial conservado y acceso controlado por rol,
de modo que el gimnasio mantiene un registro de las interacciones relevantes.

**Actores**: Socio (`MEMBER`), Entrenador (`TRAINER`), Recepción (`STAFF`), Administración
(`ADMIN`).

## Clarifications

### Session 2026-12-05

- Q: ¿Administración puede leer cualquier conversación o solo las reportadas/moderadas? → A:
  Cualquier conversación, en modo solo lectura, y cada acceso queda registrado (FR-017, US7).
- Q: ¿Los anuncios van a todos o pueden dirigirse a grupos? → A: Siempre a todos, en un único
  canal de avisos del gimnasio (US5, FR-015).
- Q: ¿Cuánto tiempo se conserva el historial? → A: Indefinidamente, salvo solicitud de supresión
  del titular (FR-021).
- Q (decisión por defecto): ¿Los socios pueden abandonar grupos? → A: Sí, los de clase, reto y
  comunidad; el canal de avisos no se abandona (FR-005).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Iniciar una conversación privada con un entrenador o con recepción (Priority: P1)

Un socio abre una conversación privada con un entrenador para resolver dudas de su entrenamiento,
o con recepción para una solicitud general. Si ya existe una conversación privada con ese mismo
interlocutor, se reutiliza en lugar de crear otra.

**Why this priority**: sin conversaciones no hay producto. Es el punto de entrada de todo lo demás
y reemplaza directamente los canales externos que usa hoy el gimnasio.

**Independent Test**: un socio inicia una conversación con un entrenador; ambos la ven en su lista
de conversaciones. Repetir la acción no crea una segunda conversación.

**Acceptance Scenarios**:

1. **Given** un socio activo y un entrenador activo del gimnasio, **When** el socio inicia una
   conversación con ese entrenador, **Then** la conversación queda disponible para ambas partes.
2. **Given** que ya existe una conversación privada entre el socio y ese entrenador, **When** el
   socio intenta crear una nueva, **Then** el sistema devuelve la conversación existente y no crea
   un duplicado.
3. **Given** un socio activo, **When** inicia una conversación con recepción, **Then** la
   conversación queda visible para todo el personal de recepción, que puede atenderla.
4. **Given** que el entrenador dejó de pertenecer al gimnasio, **When** el socio consulta la
   conversación, **Then** puede ver el historial existente, pero no puede enviar mensajes nuevos.
5. **Given** un socio, **When** intenta iniciar una conversación privada con otro socio, **Then**
   el sistema lo rechaza (las conversaciones privadas son siempre socio ↔ personal).

---

### User Story 2 - Enviar y recibir mensajes en tiempo real (Priority: P1)

Un participante envía un mensaje en una conversación y los demás participantes autorizados lo
reciben al instante si están conectados, o lo encuentran en el historial al volver.

**Why this priority**: junto con la User Story 1 forma el MVP: abrir una conversación y hablar.

**Independent Test**: dos participantes conectados a la misma conversación; uno envía un mensaje y
el otro lo recibe sin recargar. Un tercero desconectado lo ve en el historial al entrar.

**Acceptance Scenarios**:

1. **Given** una conversación existente, **When** un participante envía un mensaje, **Then** el
   mensaje queda registrado en la conversación con su autor y fecha/hora.
2. **Given** una conversación con varios participantes, **When** uno envía un mensaje, **Then**
   todos los participantes autorizados pueden verlo, y los conectados lo reciben en tiempo real.
3. **Given** un participante desconectado, **When** se reconecta, **Then** ve los mensajes
   enviados durante su ausencia, en el orden en que se enviaron.
4. **Given** un usuario que no es participante de la conversación, **When** intenta enviar o leer
   mensajes de ella, **Then** el sistema lo rechaza y registra el intento.
5. **Given** un participante que abandonó o fue retirado de la conversación, **When** consulta el
   historial, **Then** solo ve los mensajes hasta el momento de su salida y no puede enviar nuevos.

---

### User Story 3 - Consultar conversaciones y mensajes pendientes de lectura (Priority: P2)

Un participante ve la lista de sus conversaciones, ordenada por actividad reciente, con el número
de mensajes no leídos en cada una, y consulta el historial de cualquiera de ellas.

**Why this priority**: sin indicadores de no leídos, entrenadores y recepción no pueden atender a
tiempo; es lo que convierte el chat en una herramienta de trabajo.

**Independent Test**: un participante recibe mensajes en dos conversaciones; su lista muestra el
contador correcto en ambas. Al abrir una, su contador pasa a cero y el autor ve la confirmación
de lectura.

**Acceptance Scenarios**:

1. **Given** mensajes no leídos en varias conversaciones, **When** el usuario consulta sus
   conversaciones, **Then** ve cuáles tienen mensajes pendientes y cuántos.
2. **Given** una conversación con mensajes no leídos, **When** el usuario la abre y los ve,
   **Then** quedan marcados como leídos y el contador pasa a cero.
3. **Given** un mensaje enviado en una conversación privada, **When** el destinatario lo lee,
   **Then** el autor puede ver que fue leído.
4. **Given** una conversación con un historial largo, **When** el usuario se desplaza hacia
   atrás, **Then** el historial se carga por tramos sin duplicar ni omitir mensajes, aunque
   lleguen mensajes nuevos mientras tanto.

---

### User Story 4 - Participar en conversaciones grupales (Priority: P2)

El personal del gimnasio crea grupos asociados a una clase, un reto deportivo o una comunidad e
incorpora a los socios correspondientes, que pueden leer y participar en ellos.

**Why this priority**: las clases y retos son la actividad central del gimnasio; los grupos evitan
repetir el mismo mensaje uno a uno.

**Independent Test**: un entrenador crea el grupo de una clase y añade a tres socios; los cuatro
ven el grupo, sus participantes y los mensajes que se envían en él.

**Acceptance Scenarios**:

1. **Given** un socio que pertenece a una clase, **When** se incorpora al grupo de esa clase,
   **Then** puede ver los mensajes del grupo y la lista de participantes.
2. **Given** un grupo existente, **When** un socio que no forma parte de él intenta verlo,
   **Then** el sistema lo rechaza.
3. **Given** un socio en un grupo de clase, reto o comunidad, **When** decide abandonarlo,
   **Then** deja de recibir mensajes nuevos y conserva acceso solo al historial previo a su salida.
4. **Given** un grupo, **When** se incorpora un participante nuevo, **Then** ve los mensajes
   enviados desde su incorporación.

---

### User Story 5 - Publicar anuncios institucionales (Priority: P2)

El personal autorizado publica anuncios en el canal de avisos único del gimnasio, que reciben
todos los usuarios. Los destinatarios pueden leerlos, pero no responder en el canal.

**Why this priority**: sustituye las plataformas externas para avisos del gimnasio (CS-004).

**Independent Test**: un usuario de recepción publica un anuncio; todos los destinatarios lo ven
en el canal de avisos. Un socio que intenta publicar recibe un rechazo.

**Acceptance Scenarios**:

1. **Given** un usuario con rol `STAFF` o `ADMIN`, **When** publica un anuncio, **Then** el
   anuncio queda disponible para todos los usuarios en el canal de avisos único del gimnasio.
2. **Given** un usuario sin permiso de publicación (`MEMBER` o `TRAINER`), **When** intenta
   publicar un anuncio o escribir en un canal de avisos, **Then** la publicación se rechaza y el
   intento queda registrado.
3. **Given** un anuncio publicado, **When** un destinatario consulta el canal de avisos, **Then**
   lo ve con su autor y fecha de publicación.

---

### User Story 6 - Ver la disponibilidad de los participantes (Priority: P3)

Un participante ve si los demás participantes de sus conversaciones están conectados o
desconectados.

**Why this priority**: mejora la experiencia (saber si esperar respuesta), pero el chat funciona
sin ella.

**Independent Test**: un entrenador se conecta y el socio con el que conversa lo ve "en línea";
al desconectarse, pasa a "desconectado".

**Acceptance Scenarios**:

1. **Given** dos participantes de una conversación, **When** uno se conecta o desconecta,
   **Then** el otro ve el cambio de estado en pocos segundos.
2. **Given** un usuario que no comparte ninguna conversación con otro, **When** intenta consultar
   su disponibilidad, **Then** el sistema no la revela.

---

### User Story 7 - Moderar y supervisar conversaciones (Priority: P3)

Administración supervisa el uso de la plataforma y aplica acciones de moderación: ocultar
mensajes inapropiados y retirar participantes de grupos.

**Why this priority**: necesario para operar a escala, pero no bloquea el valor inicial.

**Independent Test**: un administrador oculta un mensaje de un grupo; los participantes dejan de
ver su contenido y la acción queda registrada con autor, fecha/hora y motivo.

**Acceptance Scenarios**:

1. **Given** un mensaje inapropiado en una conversación, **When** un `STAFF` o `ADMIN` lo oculta,
   **Then** los participantes ven que el mensaje fue moderado, pero no su contenido.
2. **Given** un participante de un grupo, **When** un `STAFF` o `ADMIN` lo retira, **Then** deja
   de recibir mensajes nuevos del grupo.
3. **Given** un `ADMIN`, **When** consulta cualquier conversación en la que no participa,
   **Then** puede leerla en modo solo lectura y la consulta queda registrada con autor y
   fecha/hora.
4. **Given** un `MEMBER` o `TRAINER`, **When** intenta una acción de moderación, **Then** se
   rechaza.

---

### Edge Cases

- El entrenador o el empleado de recepción deja de pertenecer al gimnasio: el historial sigue
  visible para el socio en modo solo lectura (User Story 1, escenario 4).
- Dos solicitudes simultáneas para crear la misma conversación privada: se crea una sola.
- Mensajes vacíos o que superan 2.000 caracteres: se rechazan con un mensaje claro.
- Mensajes enviados casi a la vez por varios participantes: todos los participantes los ven en el
  mismo orden.
- Pérdida de conexión durante el envío: el mensaje no se duplica al reintentar.
- Un usuario abre la misma cuenta en varios dispositivos: los mensajes y el estado de lectura se
  ven igual en todos, y aparece "en línea" mientras al menos uno esté conectado.
- Un participante retirado de un grupo intenta seguir escribiendo: se rechaza.
- Contenido con formato o código potencialmente peligroso: se muestra como texto, sin ejecutarse.
- Un socio solicita la supresión de sus datos (Habeas Data): sus datos personales se eliminan o
  anonimizan (FR-021); el resto del historial se conserva.

## Requirements *(mandatory)*

### Functional Requirements

**Conversaciones**

- **FR-001**: El sistema MUST permitir conversaciones privadas socio ↔ entrenador y
  socio ↔ recepción (RF-001), y MUST impedir conversaciones privadas socio ↔ socio.
- **FR-002**: El sistema MUST reutilizar la conversación privada existente cuando se intenta
  crear otra entre los mismos interlocutores.
- **FR-003**: El sistema MUST permitir conversaciones grupales de tipo clase, reto, comunidad y
  canal de avisos (RF-002), y MUST distinguir en todo momento las privadas de las grupales
  (RN-006).
- **FR-004**: Solo `TRAINER`, `STAFF` y `ADMIN` MUST poder crear grupos y añadir participantes.
- **FR-005**: Los socios MUST poder abandonar voluntariamente grupos de clase, reto y comunidad;
  los canales de avisos no se abandonan.
- **FR-006**: El sistema MUST mostrar la lista de participantes de una conversación a sus
  participantes (RF-005).

**Mensajes**

- **FR-007**: Los participantes MUST poder enviar mensajes de texto de 1 a 2.000 caracteres.
- **FR-008**: El sistema MUST entregar cada mensaje en tiempo real a los participantes
  conectados y conservarlo para los desconectados.
- **FR-009**: El sistema MUST conservar el historial completo de cada conversación (RF-003,
  RN-004) según la política de retención de FR-021.
- **FR-010**: El sistema MUST presentar el historial en orden cronológico y cargarlo por tramos,
  sin duplicar ni omitir mensajes aunque lleguen mensajes nuevos.
- **FR-011**: El sistema MUST evitar que un reintento de envío genere mensajes duplicados.

**Lectura y disponibilidad**

- **FR-012**: El sistema MUST indicar, por conversación, cuántos mensajes no ha leído el usuario
  (RF-004).
- **FR-013**: El sistema MUST registrar cuándo cada participante leyó los mensajes y mostrar al
  autor la confirmación de lectura.
- **FR-014**: El sistema MUST mostrar si un participante está conectado o desconectado (RF-006),
  solo a usuarios que comparten al menos una conversación con él.

**Anuncios y moderación**

- **FR-015**: Solo `STAFF` y `ADMIN` MUST poder publicar anuncios institucionales (RF-007,
  RN-003); los demás usuarios solo los leen.
- **FR-016**: Solo `STAFF` y `ADMIN` MUST poder ocultar mensajes y retirar participantes de
  grupos; un mensaje oculto conserva su registro, pero su contenido deja de mostrarse.
- **FR-017**: `ADMIN` MUST poder leer, en modo solo lectura, cualquier conversación aunque no
  participe en ella; cada acceso MUST quedar registrado con usuario, fecha/hora y conversación.
  `ADMIN` no aparece como participante ni puede escribir en esas conversaciones.

**Acceso, trazabilidad y privacidad**

- **FR-018**: Un usuario MUST poder leer y escribir únicamente en conversaciones donde participa
  o está autorizado (RN-001, RN-002); todo intento no autorizado se rechaza y se registra.
- **FR-019**: Un participante que sale o es retirado de una conversación MUST conservar acceso
  solo al historial anterior a su salida, y un participante incorporado MUST ver los mensajes
  desde su incorporación.
- **FR-020**: El sistema MUST registrar cada acción relevante (crear conversación, enviar,
  leer, añadir o retirar participantes, abandonar, publicar anuncio, moderar, acceso de
  administración, intento denegado) con fecha, hora y usuario responsable (RF-008, RN-005). Este
  registro no incluye el contenido de los mensajes.
- **FR-021**: El historial MUST conservarse de forma indefinida. Ante una solicitud de supresión
  del titular (Ley 1581 de 2012), sus datos personales MUST eliminarse o anonimizarse; la
  solicitud y su ejecución quedan registradas.
- **FR-022**: El contenido de los mensajes MUST mostrarse como texto, sin ejecutar formato o
  código incrustado.

### Key Entities *(include if feature involves data)*

- **Usuario**: persona registrada en el gimnasio, con un rol (`MEMBER`, `TRAINER`, `STAFF`,
  `ADMIN`) y un estado (activo / inactivo en el gimnasio). Se gestiona fuera de esta feature.
- **Conversación**: espacio de mensajes. Tipo privada (2 interlocutores: socio y entrenador, o
  socio y recepción) o grupal (clase, reto, comunidad, canal de avisos), con nombre para los
  grupos y fecha de creación.
- **Participante**: vínculo de un usuario con una conversación; registra fecha de incorporación,
  fecha de salida (si la hay), motivo (abandono o retirada) y hasta qué mensaje ha leído.
- **Mensaje**: texto enviado por un participante en una conversación, con autor, fecha/hora,
  orden dentro de la conversación y estado (visible u oculto por moderación).
- **Anuncio**: mensaje publicado por `STAFF` o `ADMIN` en el canal de avisos único del
  gimnasio, visible para todos los usuarios.
- **Presencia**: estado conectado/desconectado de un usuario y momento del último cambio.
- **Registro de auditoría**: acción relevante con tipo, usuario responsable, fecha/hora y
  conversación afectada, sin contenido de mensajes.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Un socio puede iniciar una conversación con un entrenador o con recepción y enviar
  su primer mensaje en menos de 30 segundos, sin salir de la plataforma (CS-001).
- **SC-002**: El 95 % de los mensajes llega a los destinatarios conectados en menos de
  0,3 segundos.
- **SC-003**: La plataforma admite al menos 1.000 usuarios conectados a la vez sin que los
  tiempos de SC-002 se degraden.
- **SC-004**: El 100 % de los mensajes enviados sigue disponible en el historial (CS-002),
  salvo los afectados por una solicitud de supresión, y la primera página del historial se muestra en menos de
  1 segundo.
- **SC-005**: Los contadores de no leídos coinciden con los mensajes realmente no leídos en el
  100 % de los casos de prueba (CS-003).
- **SC-006**: El 100 % de los anuncios se publica dentro de la plataforma, sin plataformas
  externas (CS-004), y llega a los destinatarios conectados en menos de 5 segundos.
- **SC-007**: El 100 % de las acciones relevantes y de los intentos no autorizados queda en el
  registro de auditoría con usuario, fecha y hora (CS-005).
- **SC-008**: El 0 % de los intentos de acceso a conversaciones ajenas o de publicación no
  autorizada tiene éxito en las pruebas de seguridad.
- **SC-009**: Un cambio de disponibilidad se refleja a los demás participantes en menos de
  5 segundos.

## Assumptions

- Los usuarios ya están registrados en el gimnasio; su alta, baja y rol se administran fuera de
  esta feature.
- Los usuarios se autentican con el mecanismo de identidad de la organización; esta feature solo
  consume su identidad y su rol.
- La recepción funciona como bandeja compartida: una conversación socio ↔ recepción es visible
  para todo el personal de recepción, y queda registrado quién respondió cada mensaje.
- Las conversaciones privadas pueden iniciarlas tanto el socio como el entrenador o recepción.
- Los socios pueden abandonar por su cuenta grupos de clase, reto y comunidad; los canales de
  avisos no se abandonan y la retirada administrativa la hacen `STAFF`/`ADMIN` (resuelve la
  pregunta abierta 004 del documento de entrada con una decisión por defecto).
- La incorporación de un socio a un grupo de clase la realiza el personal; la relación socio ↔
  clase viene de fuera de esta feature.
- Los mensajes son solo texto; adjuntos, imágenes, edición y borrado por el autor quedan fuera de
  esta versión.
- Fuera de alcance: videollamadas, llamadas de voz, integración con WhatsApp o redes sociales,
  pagos o facturación, gestión de membresías, agenda de entrenamientos, notificaciones por correo
  electrónico e integración con dispositivos deportivos.
- Los datos personales y de salud se tratan conforme a la Ley 1581 de 2012 (Habeas Data,
  Colombia).
