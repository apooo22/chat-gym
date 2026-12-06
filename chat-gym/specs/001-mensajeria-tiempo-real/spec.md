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
- Q (decisión por defecto): ¿Los socios pueden abandonar grupos? → A: Sí, excepto el canal de
  avisos (FR-005). Confirmado después por D15.

### Session 2026-12-05 (decisiones de negocio D1–D25)

Fuente de verdad: `docs/prompts/features/02-clarify.md`. Sus pendientes 001 (retención) y 002
(acceso de ADMIN) ya estaban resueltos en la sesión anterior y se mantienen.

- Q: ¿Quién puede iniciar conversaciones privadas? → A: El socio con entrenadores y recepción;
  el entrenador con un socio si hay relación activa en el gimnasio; recepción con socios. Solo
  pares MEMBER ↔ TRAINER y MEMBER ↔ STAFF (D1–D4, FR-001).
- Q: ¿Quién crea grupos? → A: Solo STAFF y ADMIN; los entrenadores no (D5, FR-004).
- Q: ¿Se pueden editar o eliminar mensajes? → A: No; el historial es íntegro (D9, D10, FR-023).
- Q: ¿Un participante nuevo ve los mensajes previos a su ingreso? → A: Sí (D12, FR-019).
- Q: ¿Qué significa "leído" y quién lo ve? → A: El destinatario abrió la conversación después de
  recibir el mensaje; estados ENVIADO → ENTREGADO → LEIDO, visibles para los participantes
  (D18, D19, FR-013).
- Q: ¿Un usuario puede ocultar su presencia? → A: No en esta versión (D21, FR-014).
- Q: ¿Qué estados tiene una conversación? → A: ACTIVA, ARCHIVADA (solo consulta) y CERRADA (sin
  actividad); un moderador no puede eliminar una conversación (D24, FR-024).
- Q: ¿Qué tipos de grupo existen? → A: Clase, programa deportivo, reto, evento e institucional
  (canal de avisos) (FR-003).
- Q: ¿Cómo se modera? → A: STAFF/ADMIN revisan contenido reportado, ocultan mensajes, expulsan
  de grupos y bloquean usuarios; cada acción registra usuario afectado, fecha, motivo y
  responsable (D16, D22–D25, CM-001–CM-003, FR-016, FR-025).

### Session 2026-12-05 (preguntas pendientes)

- Q: Cuando un socio se inscribe en una clase, ¿el sistema crea el grupo y lo añade
  automáticamente? → A: Opción D, conviven ambos modos: STAFF/ADMIN pueden crear grupos a mano;
  si una clase aún no tiene grupo, se crea con la primera inscripción; los socios inscritos se
  añaden y retiran solos según su inscripción, y STAFF/ADMIN pueden ajustar participantes a mano
  (NEEDS CLARIFICATION-003, FR-004, FR-026).
- Q: ¿Quién pasa una conversación a ARCHIVADA o CERRADA, cuándo, y es reversible? → A: STAFF y
  ADMIN archivan y reactivan a mano; se archiva sola cuando el entrenador o empleado deja el
  gimnasio o tras 90 días sin mensajes; un mensaje nuevo no la reactiva; solo ADMIN cierra y
  reabre una cerrada (FR-024).
- Q: ¿Qué implica bloquear a un usuario y por cuánto tiempo? → A: Queda en solo lectura en toda
  la plataforma (no envía, no inicia conversaciones, no reporta; sí lee su historial y anuncios),
  hasta una fecha o de forma indefinida; STAFF/ADMIN pueden levantarlo (D25, FR-027).
- Q: ¿Se permiten archivos adjuntos? → A: Sí: imágenes JPG/PNG de hasta 5 MB y PDF de hasta
  10 MB, con la misma visibilidad, inmutabilidad, moderación y supresión que los mensajes
  (NEEDS CLARIFICATION-004, FR-028).
- Q: ¿Cuál es la longitud máxima del texto de un mensaje? → A: 4.000 caracteres
  (NEEDS CLARIFICATION-005, FR-007).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Iniciar una conversación privada con un entrenador o con recepción (Priority: P1)

Un socio abre una conversación privada con un entrenador para resolver dudas de su entrenamiento,
o con recepción para una solicitud general. El entrenador también puede abrirla con un socio con
el que tenga una relación activa, y recepción con cualquier socio. Si ya existe una conversación
privada entre los mismos interlocutores, se reutiliza en lugar de crear otra.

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
   conversación, **Then** la conversación está ARCHIVADA: puede ver el historial, pero no enviar
   mensajes nuevos.
5. **Given** un socio, **When** intenta iniciar una conversación privada con otro socio, **Then**
   el sistema lo rechaza; tampoco se permiten entrenador ↔ entrenador ni recepción ↔ recepción.
6. **Given** un entrenador con una relación activa con un socio, **When** inicia una conversación
   con él, **Then** la conversación queda disponible para ambos; **Given** que no existe esa
   relación, **Then** se rechaza.
7. **Given** un usuario de recepción, **When** inicia una conversación con un socio, **Then** la
   conversación queda disponible para el socio y para recepción.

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
5. **Given** un participante que abandonó o fue expulsado de la conversación, **When** consulta
   el historial, **Then** solo ve los mensajes hasta el momento de su salida y no puede enviar
   nuevos.
6. **Given** un mensaje ya enviado, **When** su autor intenta editarlo o eliminarlo, **Then** el
   sistema lo rechaza: el historial se mantiene íntegro.
7. **Given** una conversación ARCHIVADA o CERRADA, **When** un participante intenta enviar un
   mensaje, **Then** el sistema lo rechaza.
8. **Given** una conversación ACTIVA, **When** un participante envía una imagen JPG/PNG de hasta
   5 MB o un PDF de hasta 10 MB, **Then** los demás participantes la reciben y pueden abrirla;
   **When** el archivo es de otro tipo o más grande, **Then** se rechaza.

---

### User Story 3 - Consultar conversaciones y mensajes pendientes de lectura (Priority: P2)

Un participante ve la lista de sus conversaciones, ordenada por actividad reciente, con el número
de mensajes no leídos en cada una, y consulta el historial de cualquiera de ellas.

**Why this priority**: sin indicadores de no leídos, entrenadores y recepción no pueden atender a
tiempo; es lo que convierte el chat en una herramienta de trabajo.

**Independent Test**: un participante recibe mensajes en dos conversaciones; su lista muestra el
contador correcto en ambas. Al abrir una, su contador pasa a cero y el autor ve el mensaje como
LEIDO.

**Acceptance Scenarios**:

1. **Given** mensajes no leídos en varias conversaciones, **When** el usuario consulta sus
   conversaciones, **Then** ve cuáles tienen mensajes pendientes y cuántos.
2. **Given** una conversación con mensajes no leídos, **When** el usuario la abre y los ve,
   **Then** quedan marcados como leídos y el contador pasa a cero.
3. **Given** un mensaje enviado, **When** queda registrado, está disponible para el destinatario
   y este abre la conversación, **Then** su estado pasa de ENVIADO a ENTREGADO y luego a LEIDO, y
   los participantes de la conversación pueden ver ese estado.
4. **Given** una conversación con un historial largo, **When** el usuario se desplaza hacia
   atrás, **Then** el historial se carga por tramos sin duplicar ni omitir mensajes, aunque
   lleguen mensajes nuevos mientras tanto.

---

### User Story 4 - Participar en conversaciones grupales (Priority: P2)

`STAFF` o `ADMIN` crean grupos asociados a una clase, un programa deportivo, un reto o un evento
del gimnasio e incorporan a los participantes, que pueden leer y participar en ellos. Un usuario
puede pertenecer a varios grupos.

**Why this priority**: las clases y retos son la actividad central del gimnasio; los grupos evitan
repetir el mismo mensaje uno a uno.

**Independent Test**: un usuario de recepción crea el grupo de una clase y añade al entrenador
y a tres socios; todos ven el grupo, sus participantes y los mensajes que se envían en él.

**Acceptance Scenarios**:

1. **Given** un socio que pertenece a una clase, **When** se incorpora al grupo de esa clase,
   **Then** puede ver los mensajes del grupo y la lista de participantes.
2. **Given** un grupo existente, **When** un socio que no forma parte de él intenta verlo,
   **Then** el sistema lo rechaza.
3. **Given** un participante de un grupo que no es el canal de avisos, **When** decide
   abandonarlo, **Then** deja de recibir mensajes nuevos y conserva acceso al historial previo a
   su salida.
4. **Given** un grupo con historial, **When** se incorpora un participante nuevo, **Then** puede
   leer también los mensajes enviados antes de su incorporación.
5. **Given** un `MEMBER` o `TRAINER`, **When** intenta crear un grupo, **Then** se rechaza.
6. **Given** una clase sin grupo, **When** se inscribe el primer socio, **Then** el grupo de la
   clase se crea automáticamente y el socio queda incorporado.
7. **Given** una clase con grupo, **When** otro socio se inscribe, **Then** se incorpora
   automáticamente; **When** un socio cancela su inscripción, **Then** sale automáticamente del
   grupo y conserva el historial anterior a su salida.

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
   publicar un anuncio o responder en el canal de avisos, **Then** se rechaza y el intento queda
   registrado (los anuncios son unidireccionales).
3. **Given** un anuncio publicado, **When** un destinatario consulta el canal de avisos, **Then**
   lo ve con su autor y fecha de publicación.
4. **Given** un usuario, **When** intenta abandonar el canal de avisos, **Then** se rechaza.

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
   **Then** el otro ve el cambio entre ONLINE y OFFLINE en menos de 5 segundos.
2. **Given** un usuario que no comparte ninguna conversación con otro, **When** intenta consultar
   su disponibilidad, **Then** el sistema no la revela.
3. **Given** un usuario, **When** busca la opción de ocultar su presencia, **Then** no existe en
   esta versión.

---

### User Story 7 - Moderar y supervisar conversaciones (Priority: P3)

Los participantes reportan contenido ofensivo o inapropiado. `STAFF` y `ADMIN` lo revisan y
aplican acciones de moderación: ocultar mensajes, expulsar participantes de grupos y bloquear
usuarios, siguiendo las políticas del gimnasio. Administración también supervisa conversaciones.

**Why this priority**: necesario para operar a escala, pero no bloquea el valor inicial.

**Independent Test**: un administrador oculta un mensaje de un grupo; los participantes dejan de
ver su contenido y la acción queda registrada con autor, fecha/hora y motivo.

**Acceptance Scenarios**:

1. **Given** un mensaje inapropiado en una conversación, **When** un `STAFF` o `ADMIN` lo oculta,
   **Then** los participantes ven que el mensaje fue moderado, pero no su contenido.
2. **Given** un participante de un grupo, **When** un `STAFF` o `ADMIN` lo expulsa, **Then**
   pierde el acceso futuro al grupo y conserva solo el historial anterior a la expulsión.
3. **Given** un `ADMIN`, **When** consulta cualquier conversación en la que no participa,
   **Then** puede leerla en modo solo lectura y la consulta queda registrada con autor y
   fecha/hora.
4. **Given** un `MEMBER` o `TRAINER`, **When** intenta una acción de moderación, **Then** se
   rechaza.
5. **Given** un mensaje que un participante considera inapropiado, **When** lo reporta, **Then**
   queda pendiente de revisión por `STAFF` o `ADMIN`.
6. **Given** cualquier acción de moderación, **When** se aplica, **Then** queda registrada con
   usuario afectado, fecha, motivo y responsable.
7. **Given** un moderador, **When** intenta eliminar una conversación completa, **Then** no
   existe esa acción; como máximo un `ADMIN` puede cerrarla.
8. **Given** una conversación ACTIVA, **When** un `STAFF` o `ADMIN` la archiva, **Then** queda en
   solo consulta; **When** un `STAFF` o `ADMIN` la reactiva, **Then** vuelve a admitir mensajes.
9. **Given** una conversación, **When** un `STAFF` intenta cerrarla o reabrirla, **Then** se
   rechaza; **When** lo hace un `ADMIN`, **Then** se aplica y queda registrado.
10. **Given** una conversación ACTIVA sin mensajes durante 90 días, **When** se cumple el plazo,
    **Then** pasa automáticamente a ARCHIVADA.
11. **Given** un usuario bloqueado, **When** intenta enviar un mensaje, iniciar una conversación
    o reportar, **Then** se rechaza; **When** consulta su historial o los anuncios, **Then**
    puede hacerlo.
12. **Given** un bloqueo con fecha de fin, **When** llega esa fecha o un `STAFF`/`ADMIN` lo
    levanta antes, **Then** el usuario recupera la escritura y queda registrado.

---

### Edge Cases

- El entrenador o el empleado de recepción deja de pertenecer al gimnasio: el historial sigue
  visible para el socio en modo solo lectura (User Story 1, escenario 4).
- Dos solicitudes simultáneas para crear la misma conversación privada: se crea una sola.
- Mensajes sin texto ni adjunto, o con más de 4.000 caracteres: se rechazan con un mensaje claro.
- Adjunto de tipo no permitido, de más tamaño del permitido, o cuyo contenido no coincide con su
  tipo declarado: se rechaza.
- Se pierde la conexión mientras se sube un adjunto: el mensaje no se publica a medias.
- Mensajes enviados casi a la vez por varios participantes: todos los participantes los ven en el
  mismo orden.
- Pérdida de conexión durante el envío: el mensaje no se duplica al reintentar.
- Un usuario abre la misma cuenta en varios dispositivos: los mensajes y el estado de lectura se
  ven igual en todos, y aparece "en línea" mientras al menos uno esté conectado.
- Un socio abandona voluntariamente el grupo de una clase en la que sigue inscrito: no se le
  vuelve a añadir automáticamente salvo que se inscriba de nuevo.
- Se recibe dos veces la misma inscripción o cancelación: el resultado es el mismo que con una
  sola.
- Un participante expulsado de un grupo intenta seguir escribiendo o leyendo mensajes nuevos: se
  rechaza.
- La relación activa entre un entrenador y un socio termina: el entrenador ya no puede iniciar
  nuevas conversaciones con ese socio.
- Contenido con formato o código potencialmente peligroso: se muestra como texto, sin ejecutarse.
- Un socio solicita la supresión de sus datos (Habeas Data): sus datos personales se eliminan o
  anonimizan (FR-021); el resto del historial se conserva.

## Requirements *(mandatory)*

### Functional Requirements

**Conversaciones**

- **FR-001**: El sistema MUST permitir conversaciones privadas solo entre `MEMBER` ↔ `TRAINER`
  y `MEMBER` ↔ `STAFF` (RF-001), y MUST rechazar `MEMBER` ↔ `MEMBER`, `TRAINER` ↔ `TRAINER` y
  `STAFF` ↔ `STAFF`. Las inicia el socio (con entrenadores y recepción), el entrenador (solo con
  socios con los que tenga relación activa en el gimnasio) o recepción (con socios).
- **FR-002**: El sistema MUST reutilizar la conversación privada existente cuando se intenta
  crear otra entre los mismos interlocutores.
- **FR-003**: El sistema MUST permitir conversaciones grupales de tipo clase, programa
  deportivo, reto, evento e institucional (canal de avisos) (RF-002), y MUST distinguir en todo
  momento las privadas de las grupales (RN-006). Un usuario puede pertenecer a varios grupos y no
  hay un límite de participantes definido.
- **FR-004**: Solo `STAFF` y `ADMIN` MUST poder crear grupos y añadir o quitar participantes
  manualmente; la única excepción es la creación y sincronización automática de grupos de clase
  (FR-026).
- **FR-005**: Los participantes MUST poder abandonar voluntariamente cualquier grupo excepto el
  canal de avisos.
- **FR-006**: El sistema MUST mostrar la lista de participantes de una conversación a sus
  participantes (RF-005).

**Mensajes**

- **FR-007**: Los participantes MUST poder enviar mensajes con texto de hasta 4.000 caracteres,
  un adjunto (FR-028) o ambos; un mensaje sin texto ni adjunto se rechaza.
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
- **FR-013**: Cada mensaje MUST tener, por destinatario, un estado de lectura: ENVIADO (quedó
  registrado), ENTREGADO (está disponible para el destinatario) y LEIDO (el destinatario abrió la
  conversación después de recibirlo). Los participantes de la conversación MUST poder ver esos
  estados.
- **FR-014**: El sistema MUST mostrar si un participante está ONLINE u OFFLINE (RF-006), solo a
  usuarios que comparten al menos una conversación con él. En esta versión el usuario no puede
  ocultar su presencia.

**Anuncios y moderación**

- **FR-015**: Solo `STAFF` y `ADMIN` MUST poder publicar anuncios institucionales (RF-007,
  RN-003); los anuncios son unidireccionales y nadie puede responderlos.
- **FR-016**: Solo `STAFF` y `ADMIN` MUST poder moderar: revisar contenido reportado, ocultar
  mensajes, expulsar participantes de grupos y bloquear usuarios. Un mensaje oculto conserva su
  registro, pero su contenido deja de mostrarse. Ningún moderador puede eliminar una conversación
  completa.
- **FR-017**: `ADMIN` MUST poder leer, en modo solo lectura, cualquier conversación aunque no
  participe en ella; cada acceso MUST quedar registrado con usuario, fecha/hora y conversación.
  `ADMIN` no aparece como participante ni puede escribir en esas conversaciones.

**Acceso, trazabilidad y privacidad**

- **FR-018**: Un usuario MUST poder leer y escribir únicamente en conversaciones donde participa
  o está autorizado (RN-001, RN-002); todo intento no autorizado se rechaza y se registra.
- **FR-019**: Un participante que abandona o es expulsado de una conversación MUST perder el
  acceso futuro y conservar solo el historial anterior a su salida. Un participante que se
  incorpora a un grupo MUST poder leer también los mensajes anteriores a su ingreso.
- **FR-020**: El sistema MUST registrar cada acción relevante (crear conversación, enviar,
  leer, añadir o expulsar participantes, abandonar, cambiar de estado, publicar anuncio, reportar,
  moderar, bloquear, acceso de administración, intento denegado) con fecha, hora y usuario responsable (RF-008, RN-005). Este
  registro no incluye el contenido de los mensajes.
- **FR-021**: El historial MUST conservarse de forma indefinida. Ante una solicitud de supresión
  del titular (Ley 1581 de 2012), sus datos personales MUST eliminarse o anonimizarse; la
  solicitud y su ejecución quedan registradas.
- **FR-022**: El contenido de los mensajes MUST mostrarse como texto, sin ejecutar formato o
  código incrustado.
- **FR-023**: Ningún usuario MUST poder editar ni eliminar mensajes enviados; los mensajes no se
  eliminan automáticamente.
- **FR-024**: Toda conversación MUST estar en uno de estos estados: ACTIVA (intercambio normal),
  ARCHIVADA (solo consulta del historial) o CERRADA (finalizada administrativamente, sin
  actividad adicional). Transiciones:
  - ACTIVA → ARCHIVADA: a mano por `STAFF` o `ADMIN`; automáticamente cuando el entrenador o el
    empleado de una conversación privada deja de pertenecer al gimnasio, o tras 90 días sin
    mensajes.
  - ARCHIVADA → ACTIVA: solo a mano por `STAFF` o `ADMIN`; un mensaje nuevo no la reactiva
    (no se admiten mensajes en ARCHIVADA).
  - ACTIVA o ARCHIVADA → CERRADA, y CERRADA → ACTIVA: solo `ADMIN`.
  Todo cambio de estado queda auditado con responsable (usuario o sistema) y motivo.
- **FR-027**: `STAFF` y `ADMIN` MUST poder bloquear a un usuario con motivo, hasta una fecha o de
  forma indefinida. Un usuario bloqueado queda en solo lectura en toda la plataforma: no envía
  mensajes, no inicia conversaciones ni reporta, pero sigue leyendo su historial y los anuncios.
  El bloqueo termina al llegar su fecha o cuando `STAFF`/`ADMIN` lo levantan.
- **FR-028**: Un mensaje MUST poder llevar un adjunto: imagen JPG o PNG de hasta 5 MB, o PDF de
  hasta 10 MB; cualquier otro tipo o tamaño se rechaza con un mensaje claro. El adjunto solo es
  visible para quien puede ver la conversación, no se puede editar ni borrar, se oculta junto con
  su mensaje al moderarlo y se elimina o anonimiza ante una solicitud de supresión (FR-021).
- **FR-025**: Los participantes MUST poder reportar un mensaje como ofensivo o inapropiado; el
  reporte queda pendiente de revisión por `STAFF` o `ADMIN`. Toda acción de moderación MUST
  registrar usuario afectado, fecha, motivo y responsable, y ser auditable (CM-001–CM-003).
- **FR-026**: Al recibir la inscripción de un socio en una clase, el sistema MUST crear el grupo de
  esa clase si aún no existe e incorporar al socio; al recibir la cancelación, MUST retirarlo del
  grupo (conserva el historial anterior a su salida). Estas acciones quedan auditadas con el
  sistema como responsable.

### Key Entities *(include if feature involves data)*

- **Usuario**: persona registrada en el gimnasio, con un rol (`MEMBER`, `TRAINER`, `STAFF`,
  `ADMIN`) y un estado (activo / inactivo en el gimnasio). Se gestiona fuera de esta feature.
- **Conversación**: espacio de mensajes. Tipo privada (2 interlocutores: socio y entrenador, o
  socio y recepción) o grupal (clase, programa deportivo, reto, evento, institucional), con
  nombre para los grupos, fecha de creación y estado (ACTIVA, ARCHIVADA, CERRADA).
- **Participante**: vínculo de un usuario con una conversación; registra fecha de incorporación,
  fecha de salida (si la hay), motivo (abandono o expulsión) y hasta qué mensaje ha leído.
- **Mensaje**: texto inmutable enviado por un participante en una conversación, con autor,
  fecha/hora, orden dentro de la conversación, visibilidad (visible u oculto por moderación) y
  estado de lectura por destinatario (ENVIADO, ENTREGADO, LEIDO).
- **Adjunto**: archivo (imagen JPG/PNG o PDF) ligado a un mensaje, con nombre, tipo y tamaño.
- **Reporte**: señalamiento de un mensaje por un participante, con motivo y estado de revisión.
- **Acción de moderación**: ocultar mensaje, expulsar participante o bloquear usuario, con
  usuario afectado, fecha, motivo y responsable.
- **Bloqueo**: restricción de un usuario a solo lectura, con motivo, responsable, fecha de inicio
  y fecha de fin opcional.
- **Anuncio**: mensaje publicado por `STAFF` o `ADMIN` en el canal de avisos único del
  gimnasio, visible para todos los usuarios.
- **Presencia**: estado ONLINE/OFFLINE de un usuario y momento del último cambio.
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
  salvo los afectados por una solicitud de supresión, y la primera página del historial se
  muestra en menos de 1 segundo.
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
- La "relación activa" entre entrenador y socio (por ejemplo, entrenador asignado o socio
  inscrito en su clase) la provee el gimnasio desde fuera de esta feature.
- Las inscripciones y cancelaciones de clases las gestiona el sistema del gimnasio; GymChat
  recibe esos avisos para sincronizar los grupos de clase (FR-026). La agenda de clases sigue
  fuera de alcance.
- Cualquier participante puede reportar un mensaje de una conversación a la que pertenece.
- Cada mensaje lleva como máximo un adjunto.
- Fuera de alcance: videollamadas, llamadas de voz, integración con WhatsApp o redes sociales,
  pagos o facturación, gestión de membresías, agenda de entrenamientos, notificaciones por correo
  electrónico e integración con dispositivos deportivos.
- Los datos personales y de salud se tratan conforme a la Ley 1581 de 2012 (Habeas Data,
  Colombia).
