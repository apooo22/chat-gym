# Checklist de la Feature 001: Mensajería entre Socios y Personal del Gimnasio

> Esta lista de chequeo se utiliza durante el refinamiento, planificación, desarrollo y validación de la feature.
>
> Ningún ítem puede marcarse como completado sin evidencia verificable.

---

# 1. Validación de negocio

## Alcance funcional

- [ ] La necesidad de negocio está claramente definida.
- [ ] Los actores involucrados han sido identificados.
- [ ] Los casos de uso principales están documentados.
- [ ] Los escenarios alternativos fueron analizados.
- [ ] Los escenarios límite fueron documentados.
- [ ] No existen contradicciones entre la spec y el clarify.

## Reglas de negocio

- [ ] Todas las reglas de negocio tienen identificador (RN-xxx).
- [ ] Las reglas de negocio son verificables.
- [ ] No existen reglas ambiguas.
- [ ] Las restricciones por rol están claramente definidas.
- [ ] Los permisos de acceso están documentados.

## Criterios de éxito

- [ ] Todos los criterios de éxito son medibles.
- [ ] Los criterios de éxito están alineados con la necesidad de negocio.
- [ ] Los criterios de éxito pueden validarse mediante pruebas.

---

# 2. Validación de clarificaciones

## Decisiones documentadas

- [ ] Las decisiones de negocio críticas fueron resueltas.
- [ ] Las preguntas abiertas están registradas.
- [ ] No existen decisiones técnicas dentro del clarify.
- [ ] La visibilidad de conversaciones está definida.
- [ ] La creación de grupos está definida.
- [ ] Las reglas de moderación están definidas.
- [ ] Los criterios de publicación de anuncios están definidos.
- [ ] Los estados de lectura están definidos.
- [ ] Los estados de presencia están definidos.

## Ambigüedades

- [ ] No existen términos ambiguos.
- [ ] No existen reglas contradictorias.
- [ ] Todas las excepciones están documentadas.

---

# 3. Validación de contratos

## API First

- [ ] Los contratos OpenAPI fueron definidos antes del desarrollo.
- [ ] Los contratos AsyncAPI fueron definidos antes del desarrollo.
- [ ] Todos los endpoints existen en el contrato.
- [ ] Todos los eventos WebSocket existen en el contrato.
- [ ] No existen endpoints fuera de especificación.

## Calidad del contrato

- [ ] El contrato valida correctamente con Spectral.
- [ ] Los errores utilizan RFC 9457.
- [ ] Los DTOs se generan automáticamente.
- [ ] No existe código generado modificado manualmente.

---

# 4. Validación de arquitectura

## Arquitectura Hexagonal

- [ ] El dominio no depende de Spring.
- [ ] El dominio no depende de JPA.
- [ ] El dominio no depende de Jackson.
- [ ] Los casos de uso pertenecen al módulo application.
- [ ] Ningún adaptador depende de otro adaptador.

## Modelo de dominio

- [ ] Las entidades representan conceptos de negocio.
- [ ] Los Value Objects son inmutables.
- [ ] Los agregados protegen las reglas de negocio.
- [ ] Los eventos de dominio fueron identificados.

## ArchUnit

- [ ] Todas las reglas arquitectónicas pasan.
- [ ] No existen dependencias prohibidas.
- [ ] Los nombres de paquetes cumplen la convención definida.

---

# 5. Validación de pruebas

## TDD

- [ ] Los tests fueron escritos antes de la implementación.
- [ ] Existe evidencia de ciclo Red → Green → Refactor.
- [ ] Los commits reflejan la práctica TDD.

## Unit Tests

- [ ] Los casos de uso tienen pruebas unitarias.
- [ ] Las reglas de negocio tienen pruebas unitarias.
- [ ] Los Value Objects tienen pruebas unitarias.

## Integration Tests

- [ ] Existen pruebas de integración.
- [ ] Se utiliza PostgreSQL real mediante Testcontainers.
- [ ] No se utiliza H2.
- [ ] Los escenarios críticos están cubiertos.

## Cobertura

- [ ] gymchat-domain alcanza ≥ 90%.
- [ ] gymchat-application alcanza ≥ 90%.
- [ ] La cobertura global alcanza ≥ 80%.
- [ ] JaCoCo genera reporte agregado.

## Mutation Testing

- [ ] PIT ejecuta correctamente.
- [ ] Mutation Score ≥ 75%.
- [ ] No existen mutantes críticos sobrevivientes.

---

# 6. Validación de seguridad

## Autenticación

- [ ] El usuario debe autenticarse para acceder al sistema.
- [ ] Los permisos se validan por rol.
- [ ] Los permisos se validan por conversación.

## Privacidad

- [ ] Solo participantes autorizados pueden leer mensajes.
- [ ] Los datos personales están protegidos.
- [ ] No se exponen conversaciones ajenas.

## Protección

- [ ] Existe validación de entrada.
- [ ] Existe sanitización de mensajes.
- [ ] Existe control de abuso.
- [ ] Las dependencias no contienen vulnerabilidades críticas.

---

# 7. Validación de observabilidad

## Logging

- [ ] Se registran eventos relevantes.
- [ ] Existe correlation-id.
- [ ] No se registra contenido de mensajes.
- [ ] No se registran datos sensibles.

## Monitoreo

- [ ] Existen métricas de negocio.
- [ ] Existen métricas técnicas.
- [ ] Existen health checks.

---

# 8. Validación de Docker

## Imagen

- [ ] La imagen se construye correctamente.
- [ ] Se utiliza usuario no-root.
- [ ] Existe health check.

## Configuración

- [ ] No existen secretos en el repositorio.
- [ ] La configuración utiliza variables de entorno.
- [ ] La misma imagen puede promoverse entre ambientes.

---

# 9. Definition of Done

## Calidad

- [ ] ./mvnw clean verify finaliza correctamente.
- [ ] Checkstyle en verde.
- [ ] Spotless en verde.
- [ ] Enforcer en verde.
- [ ] ArchUnit en verde.
- [ ] JaCoCo en verde.

## Documentación

- [ ] La spec fue actualizada.
- [ ] El clarify fue actualizado.
- [ ] El plan fue actualizado.
- [ ] Las tareas fueron actualizadas.
- [ ] La documentación refleja el comportamiento real.

## Entrega

- [ ] La feature cumple los requisitos funcionales.
- [ ] La feature cumple las reglas de negocio.
- [ ] La feature fue validada por el Product Owner.
- [ ] La feature puede ser liberada a producción.

---

# Resultado Final

## Estado

- [ ] APROBADA
- [ ] REQUIERE AJUSTES
- [ ] RECHAZADA

## Observaciones

_________________________________________________

_________________________________________________

_________________________________________________

## Responsable de validación

Nombre: _______________________________

Fecha: ________________________________

Firma: ________________________________