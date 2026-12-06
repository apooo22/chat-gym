package com.gymchat.adapter.out.persistence.conversation;

import com.gymchat.application.port.out.InstitutionalChannel;
import com.gymchat.domain.conversation.ConversationId;
import com.gymchat.domain.user.UserId;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** T031: pertenencia al canal de avisos (R-09); idempotente. */
@Component
class JdbcInstitutionalChannel implements InstitutionalChannel {

  private final JdbcClient jdbc;

  JdbcInstitutionalChannel(JdbcClient jdbc) {
    this.jdbc = jdbc;
  }

  @Override
  public void ensureMember(UserId userId) {
    jdbc.sql(
            "insert into participants (conversation_id, user_id) values (?, ?)"
                + " on conflict (conversation_id, user_id) do nothing")
        .param(ConversationId.INSTITUTIONAL_CHANNEL.value())
        .param(userId.value())
        .update();
  }
}
