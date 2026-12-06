package com.gymchat.domain.event;

import java.time.Instant;

/**
 * Hecho de negocio ocurrido en un agregado (data-model.md §3). Se publica tras confirmar la
 * transacción. Se sellará cuando existan los eventos de las historias de usuario.
 */
public interface DomainEvent {

  Instant occurredAt();
}
