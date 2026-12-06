package com.gymchat.adapter.out.persistence.integration;

import com.gymchat.application.port.out.IntegrationEventLog;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** T031: idempotencia de eventos de integración (R-05) con {@code on conflict do nothing}. */
@Component
class JdbcIntegrationEventLog implements IntegrationEventLog {

  private final JdbcClient jdbc;

  JdbcIntegrationEventLog(JdbcClient jdbc) {
    this.jdbc = jdbc;
  }

  @Override
  public boolean registerIfNew(UUID eventId, String type) {
    int inserted =
        jdbc.sql(
                "insert into integration_events (event_id, type) values (?, ?)"
                    + " on conflict (event_id) do nothing")
            .param(eventId)
            .param(type)
            .update();
    return inserted == 1;
  }
}
