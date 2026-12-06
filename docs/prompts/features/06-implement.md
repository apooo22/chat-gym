# Prompt – Implementación de la Feature 001: Mensajería entre Socios y Personal del Gimnasio

> Entrada para `/speckit-implement`.
>
> Utilizar como fuentes de verdad:
>
> - 01-specify.md
> - 02-clarify.md
> - 04-plan.md
> - 05-tasks.md
> - constitution.md
>
> Este documento define cómo ejecutar la implementación.
>
> No modifica requisitos de negocio ni arquitectura previamente aprobados.

---

# Alcance de cada ejecución

## Regla 1

Ejecutar únicamente la fase solicitada.

Ejemplos:

```text
Fase 1 - Setup
Fase 2 - Contratos
Fase 3 - Dominio
Fase 4 - Casos de Uso
Fase 5 - Persistencia
Fase 6 - REST
Fase 7 - WebSocket
```

No adelantarse a fases futuras.

---

## Regla 2

Implementar únicamente tareas presentes en:

```text
05-tasks.md
```

Si se detecta una tarea faltante:

- Detener implementación.
- Registrar propuesta.
- Solicitar validación.

---

## Regla 3

La especificación funcional siempre tiene prioridad.

Orden de precedencia:

```text
01-specify.md
        ↓
02-clarify.md
        ↓
constitution.md
        ↓
04-plan.md
        ↓
05-tasks.md
```

---

# Ciclo Test First (NO NEGOCIABLE)

Toda tarea seguirá el siguiente flujo.

## Paso 1

Escribir la prueba.

---

## Paso 2

Ejecutar la prueba.

Demostrar resultado:

```text
FAILED
```

---

## Paso 3

Implementar el mínimo código necesario.

Objetivo:

```text
GREEN
```

---

## Paso 4

Refactorizar manteniendo todas las pruebas en verde.

---

## Regla

No implementar código sin una prueba previa.

---

# Cumplimiento del Principio API First

Antes de crear cualquier controlador o handler:

## REST

Debe existir contrato OpenAPI.

---

## WebSocket

Debe existir contrato AsyncAPI.

---

## Validaciones

- No crear endpoints manualmente.
- No exponer operaciones fuera de contrato.
- No modificar código generado.

---

# Reglas del Dominio

## Permitido

- Entidades
- Value Objects
- Aggregates
- Domain Events
- Excepciones de dominio

---

## Prohibido

- Spring
- JPA
- Jackson
- Anotaciones de infraestructura

---

## Dependencias prohibidas

```text
org.springframework*
jakarta.persistence*
com.fasterxml.jackson*
```

---

# Reglas de Casos de Uso

Los casos de uso deben:

- Orquestar comportamiento.
- Validar reglas de negocio.
- Utilizar únicamente puertos.

---

## No deben

- Acceder a bases de datos.
- Conocer REST.
- Conocer WebSocket.
- Conocer JPA.

---

# Reglas de Adaptadores

## Adapter In REST

Responsabilidades:

- Recibir requests.
- Validar entrada.
- Invocar casos de uso.
- Mapear respuestas.

---

## Adapter In WebSocket

Responsabilidades:

- Recibir eventos.
- Invocar casos de uso.
- Propagar respuestas.

---

## Adapter Out Persistence

Responsabilidades:

- Persistencia.
- Consultas.
- Mapeo JPA ↔ Dominio.

---

## Adapter Out Notification

Responsabilidades:

- Notificaciones.
- Integraciones externas.

---

## Restricción

Ningún adaptador puede depender de otro adaptador.

---

# Reglas de Persistencia

## Migraciones

Toda modificación estructural requiere:

```text
Flyway Migration
```

---

## Prohibido

```text
ddl-auto=update
```

---

## Entidades JPA

Deben ser separadas del dominio.

---

## Mapeo

Utilizar:

```text
MapStruct
```

---

# Reglas de Seguridad

Toda nueva funcionalidad debe validar:

## Autenticación

Usuario autenticado.

---

## Autorización

Validación por:

- Rol.
- Participación en conversación.

---

## Regla de Negocio

Un usuario no puede acceder a conversaciones donde no participa.

---

# Reglas para WebSocket

## Antes de enviar mensajes

Validar:

- Usuario autenticado.
- Participación en conversación.
- Conversación activa.

---

## Eventos mínimos

- Mensaje enviado.
- Mensaje recibido.
- Mensaje leído.
- Usuario conectado.
- Usuario desconectado.

---

# Reglas para Pruebas

## Unitarias

Ubicación:

```text
gymchat-domain
gymchat-application
```

Patrón:

```text
*Test.java
```

---

## Integración*
Patrón:

```text
*IT.java
```

--*

## Infraestructura

Obligatorio:*
```text
Testcontainers
PostgreSQL*16
```

---

## Prohibido

```text*H2
```

---

# Criterios de Calida*

## Cobertura mínima

### gymchat*domain

```text
90%
```

### gymch*t-application

```text
90%
```

##* Global

```text
80%
```

---

## *utation Testing

Objetivo:

```tex*
75%
```

mínimo.

---

## ArchUni*

Todas las reglas deben pasar.

-*-

## Spotless

Sin errores.

---
*## Checkstyle

Sin errores.

---

*# Enforcer

Sin errores.

---

# C*eckpoint de cierre por fase

Antes*de dar una fase por terminada veri*icar:

- [ ] Código compilando.
- * ] Tests unitarios en verde.
- [ ]*Tests integración en verde.
- [ ] *rchUnit en verde.
- [ ] Sin depend*ncias prohibidas.
- [ ] Sin warnin*s críticos.
- [ ] Documentación ac*ualizada.

---

# Comandos de vali*ación

## Verificación completa

`*`bash
./mvnw clean verify
```

---*
## Mutation Testing

```bash
./mv*w verify -Pmutation
```

---

## S*guridad

```bash
./mvnw verify -Ps*curity
```

---

# Definition of D*ne

La fase se considera terminada cuando:

- El comportamiento cumple la especificación.
- Los contratos fueron respetados.
- Las pruebas fueron escritas primero.
- Todas las pruebas están en verde.
- La arquitectura cumple la constitución.
- No existen violaciones de ArchUnit.
- La cobertura alcanza los umbrales definidos.
- La imagen Docker construye correctamente.
- La documentación está actualizada.

---

# Criterios de rechazo

La implementación debe rechazarse si ocurre cualquiera de las siguientes situaciones:

- Se implementa código sin prueba previa.
- Se modifica código generado.
- Se viola la arquitectura hexagonal.
- Se agrega una dependencia no aprobada.
- Se rompe el contrato OpenAPI o AsyncAPI.
- Se utiliza H2.
- Se incumplen los umbrales de calidad.
- Se incumple cualquier principio de la constitución.