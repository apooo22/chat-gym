package com.gymchat.adapter.out.persistence.audit;

import com.gymchat.application.audit.AuditEntry;
import com.gymchat.application.port.out.AuditLog;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

/** T030: registro de auditoría con el identificador de correlación de la petición en curso. */
@Component
class JpaAuditLog implements AuditLog {

  static final String CORRELATION_ID_KEY = "correlationId";

  private final AuditEventJpaRepository repository;
  private final AuditPersistenceMapper mapper;

  JpaAuditLog(AuditEventJpaRepository repository, AuditPersistenceMapper mapper) {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public void record(AuditEntry entry) {
    repository.saveAndFlush(mapper.toEntity(entry, MDC.get(CORRELATION_ID_KEY)));
  }
}
