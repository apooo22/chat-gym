package com.gymchat.application.port.out;

import com.gymchat.domain.user.UserId;

/** Membresía del canal de avisos, del que forman parte todos los usuarios activos (R-09). */
public interface InstitutionalChannel {

  void ensureMember(UserId userId);
}
