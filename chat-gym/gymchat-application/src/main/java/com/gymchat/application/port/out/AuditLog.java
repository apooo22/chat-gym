package com.gymchat.application.port.out;

import com.gymchat.application.audit.AuditEntry;

/** Registro de auditoría de solo inserción, en la misma transacción del caso de uso (R-14). */
public interface AuditLog {

  void record(AuditEntry entry);
}
