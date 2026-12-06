package com.gymchat.adapter.in.websocket.publish;

import com.gymchat.application.event.RealtimeNotification;
import com.gymchat.application.port.out.EventPublisher;
import com.gymchat.domain.user.UserId;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/**
 * T036: entrega cada evento en la cola privada {@code /user/queue/events} de sus destinatarios
 * (R-03). La traducción de cada evento de dominio a su esquema AsyncAPI se añade con las historias
 * que los emiten.
 */
@Component
public class StompEventPublisher implements EventPublisher {

  static final String EVENTS_QUEUE = "/queue/events";

  private final SimpMessagingTemplate messagingTemplate;

  public StompEventPublisher(SimpMessagingTemplate messagingTemplate) {
    this.messagingTemplate = messagingTemplate;
  }

  @Override
  public void publish(RealtimeNotification notification) {
    for (UserId recipient : notification.recipients()) {
      messagingTemplate.convertAndSendToUser(recipient.value(), EVENTS_QUEUE, notification.event());
    }
  }
}
