package com.gymchat.adapter.out.persistence.audit;

import com.gymchat.application.audit.AuditEntry;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** Traducción de {@link AuditEntry} a su fila (MapStruct). */
@Mapper
interface AuditPersistenceMapper {

  @Mapping(target = "id", expression = "java(java.util.UUID.randomUUID())")
  @Mapping(target = "type", expression = "java(entry.type().name())")
  @Mapping(target = "actor", expression = "java(entry.actor().value())")
  @Mapping(target = "occurredAt", source = "entry.occurredAt")
  @Mapping(
      target = "conversationId",
      expression =
          "java(entry.conversationId().map(com.gymchat.domain.conversation.ConversationId::value)"
              + ".orElse(null))")
  @Mapping(
      target = "affectedUserId",
      expression =
          "java(entry.affectedUserId().map(com.gymchat.domain.user.UserId::value).orElse(null))")
  @Mapping(
      target = "reason",
      expression = "java(entry.reason().map(com.gymchat.domain.shared.Reason::value).orElse(null))")
  @Mapping(target = "correlationId", source = "correlationId")
  AuditEventEntity toEntity(AuditEntry entry, String correlationId);
}
