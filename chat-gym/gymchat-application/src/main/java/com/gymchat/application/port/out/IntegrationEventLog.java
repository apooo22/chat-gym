package com.gymchat.application.port.out;

import java.util.UUID;

/** Idempotencia de la integración con el sistema del gimnasio (R-05). */
public interface IntegrationEventLog {

  /**
   * Registra el evento.
   *
   * @return {@code false} si ya se había procesado
   */
  boolean registerIfNew(UUID eventId, String type);
}
