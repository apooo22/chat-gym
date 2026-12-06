# Especificación de la Feature 001: Mensajería entre Socios y Personal del Gimnasio

## Nombre corto de la feature

mensajeria-tiempo-real

---

## Necesidad de negocio

Los gimnasios necesitan un canal de comunicación centralizado entre socios y personal para resolver dudas, coordinar entrenamientos, gestionar solicitudes y difundir información importante.

Actualmente la comunicación suele realizarse mediante aplicaciones externas, llamadas telefónicas o mensajes dispersos, dificultando el seguimiento de conversaciones y la trazabilidad de las solicitudes.

GymChat permitirá que los socios interactúen directamente con entrenadores y personal del gimnasio mediante conversaciones privadas y grupales, manteniendo un historial accesible y controlado por los roles autorizados.

La solución debe facilitar la comunicación diaria sin perder contexto y permitir que el gimnasio mantenga un registro de todas las interacciones relevantes.

---

## Necesidades de consulta

### Para Socios

- Consultar todas las conversaciones en las que participan.
- Consultar el historial de una conversación.
- Ver si existen mensajes no leídos.
- Identificar qué participantes forman parte de una conversación.
- Conocer si otro participante se encuentra disponible.

### Para Entrenadores

- Consultar conversaciones activas con sus socios.
- Consultar historial completo de conversaciones asignadas.
- Recibir nuevos mensajes enviados por los socios.
- Gestionar comunicaciones relacionadas con entrenamientos y seguimiento deportivo.

### Para Recepción

- Consultar conversaciones iniciadas por socios.
- Atender solicitudes, dudas o requerimientos generales.
- Mantener trazabilidad de la comunicación realizada.

### Para Administración

- Consultar conversaciones cuando las políticas internas lo permitan.
- Gestionar anuncios institucionales.
- Supervisar el uso adecuado de la plataforma.
- Aplicar acciones de moderación cuando sea necesario.

---

## Alcance funcional

La plataforma permitirá:

### Conversaciones privadas

- Socio ↔ Entrenador
- Socio ↔ Recepción

### Conversaciones grupales

- Clases grupales.
- Retos deportivos.
- Comunidades organizadas por el gimnasio.
- Canales de avisos institucionales.

### Gestión de mensajes

- Envío de mensajes.
- Recepción de mensajes.
- Consulta de historial.
- Confirmación de lectura.
- Visualización de disponibilidad de participantes.

---

## Historias de usuario priorizadas

### HU-001 - Iniciar conversación con un entrenador

**Como** socio

**Quiero** iniciar una conversación con un entrenador

**Para** resolver dudas relacionadas con mi entrenamiento.

#### Escenario principal

**Dado** que existe un entrenador disponible

**Cuando** el socio inicia una nueva conversación

**Entonces** la conversación queda disponible para ambas partes.

#### Escenario alternativo

**Dado** que la conversación ya existe

**Cuando** el socio intenta crear una nueva

**Entonces** se utiliza la conversación existente.

#### Escenario límite

**Dado** que el entrenador deja de pertenecer al gimnasio

**Cuando** el socio consulta la conversación

**Entonces** puede visualizar el historial existente.

---

### HU-002 - Enviar un mensaje

**Como** participante de una conversación

**Quiero** enviar un mensaje

**Para** comunicar información a otros participantes.

#### Escenario principal

**Dado** que la conversación existe

**Cuando** el participante envía un mensaje

**Entonces** el mensaje queda registrado en la conversación.

#### Escenario alternativo

**Dado** que existen múltiples participantes

**Cuando** uno de ellos envía un mensaje

**Entonces** todos los participantes autorizados pueden visualizarlo.

#### Escenario límite

**Dado** que un participante abandona la conversación

**Cuando** consulta posteriormente el historial permitido

**Entonces** solo puede acceder a la información autorizada por las políticas del negocio.

---

### HU-003 - Consultar mensajes pendientes

**Como** participante

**Quiero** identificar mensajes no leídos

**Para** conocer si tengo conversaciones pendientes de revisar.

#### Escenario principal

**Dado** que existen mensajes pendientes

**Cuando** el usuario consulta sus conversaciones

**Entonces** puede identificar cuáles requieren atención.

---

### HU-004 - Participar en un grupo de clase

**Como** socio

**Quiero** formar parte de una conversación grupal asociada a una clase

**Para** recibir información y participar en la comunicación de la actividad.

#### Escenario principal

**Dado** que el socio pertenece a una clase

**Cuando** se incorpora al grupo correspondiente

**Entonces** puede visualizar la información compartida dentro del grupo.

---

### HU-005 - Publicar anuncios institucionales

**Como** personal autorizado

**Quiero** publicar anuncios

**Para** informar a los socios sobre novedades relevantes.

#### Escenario principal

**Dado** que el usuario tiene permisos de publicación

**Cuando** genera un nuevo anuncio

**Entonces** el anuncio queda disponible para los destinatarios definidos.

#### Escenario límite

**Dado** que un usuario no autorizado intenta publicar un anuncio

**Cuando** realiza la acción

**Entonces** la publicación debe ser rechazada.

---

## Requisitos funcionales

### RF-001

El sistema debe permitir conversaciones privadas entre socios y personal autorizado.

### RF-002

El sistema debe permitir conversaciones grupales.

### RF-003

El sistema debe conservar el historial de conversaciones.

### RF-004

El sistema debe permitir identificar mensajes pendientes de lectura.

### RF-005

El sistema debe permitir visualizar participantes de una conversación.

### RF-006

El sistema debe permitir conocer la disponibilidad de los participantes.

### RF-007

El sistema debe permitir la publicación de anuncios institucionales por usuarios autorizados.

### RF-008

El sistema debe mantener trazabilidad de las acciones relevantes realizadas en las conversaciones.

---

## Reglas de negocio

### RN-001

Un usuario únicamente puede participar en conversaciones para las cuales haya sido autorizado.

### RN-002

Solo los participantes de una conversación pueden acceder a su contenido.

### RN-003

Solo el personal autorizado puede publicar anuncios institucionales.

### RN-004

Toda conversación debe conservar su historial.

### RN-005

Toda acción relevante debe quedar registrada con fecha, hora y usuario responsable.

### RN-006

La plataforma debe diferenciar conversaciones privadas y grupales.

---

## Criterios de éxito

### CS-001

Un socio puede comunicarse con el personal autorizado desde una única plataforma.

### CS-002

El historial de conversaciones permanece disponible para consulta.

### CS-003

Los participantes pueden identificar mensajes pendientes.

### CS-004

La gestión de anuncios institucionales se realiza sin utilizar plataformas externas.

### CS-005

Existe trazabilidad de las interacciones realizadas dentro del sistema.

---

## Supuestos

- Los usuarios ya se encuentran registrados en el gimnasio.
- Los roles de cada usuario son administrados externamente por la organización.
- Los participantes poseen permisos válidos para acceder a las conversaciones.

---

## Fuera de alcance

- Videollamadas.
- Llamadas de voz.
- Integraciones con WhatsApp.
- Integraciones con redes sociales.
- Compartición de pagos o facturación.
- Gestión de membresías.
- Agenda de entrenamientos.
- Notificaciones por correo electrónico.
- Integración con dispositivos deportivos.

---

## Preguntas abiertas

### NEEDS CLARIFICATION-001

¿Los administradores pueden consultar cualquier conversación o solo aquellas reportadas o moderadas?

### NEEDS CLARIFICATION-002

¿Los anuncios institucionales son visibles para todos los usuarios o pueden dirigirse a grupos específicos?

### NEEDS CLARIFICATION-003

¿Cuánto tiempo debe conservarse el historial de conversaciones?

### NEEDS CLARIFICATION-004

¿Los participantes pueden abandonar grupos voluntariamente o únicamente mediante gestión administrativa?