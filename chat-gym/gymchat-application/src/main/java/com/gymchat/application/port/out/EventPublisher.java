package com.gymchat.application.port.out;

import com.gymchat.application.event.RealtimeNotification;

/** Distribuye eventos en tiempo real a los usuarios indicados (R-03). */
public interface EventPublisher {

  void publish(RealtimeNotification notification);
}
