package com.gymchat.application.event;

import com.gymchat.domain.event.DomainEvent;
import com.gymchat.domain.shared.InvalidValueException;
import com.gymchat.domain.user.UserId;
import java.util.Set;

/** Evento de dominio y los usuarios que deben recibirlo en tiempo real. */
public record RealtimeNotification(Set<UserId> recipients, DomainEvent event) {

  public RealtimeNotification {
    if (recipients == null || event == null) {
      throw new InvalidValueException("La notificación requiere destinatarios y evento");
    }
    recipients = Set.copyOf(recipients);
  }
}
