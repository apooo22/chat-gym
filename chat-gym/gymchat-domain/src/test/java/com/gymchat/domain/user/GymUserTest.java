package com.gymchat.domain.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.gymchat.domain.shared.InvalidValueException;
import org.junit.jupiter.api.Test;

class GymUserTest {

  private static final UserId ID = new UserId("socio-1");

  @Test
  void createsAnActiveUser() {
    GymUser user = GymUser.of(ID, "  Ana Pérez ", Role.MEMBER, true);
    assertThat(user.displayName()).isEqualTo("Ana Pérez");
    assertThat(user.active()).isTrue();
    assertThat(user.erased()).isFalse();
  }

  @Test
  void rejectsInvalidDisplayNames() {
    assertThatThrownBy(() -> GymUser.of(ID, " ", Role.MEMBER, true))
        .isInstanceOf(InvalidValueException.class);
    assertThatThrownBy(() -> GymUser.of(ID, "x".repeat(121), Role.MEMBER, true))
        .isInstanceOf(InvalidValueException.class);
    assertThatThrownBy(() -> GymUser.of(ID, null, Role.MEMBER, true))
        .isInstanceOf(InvalidValueException.class);
  }

  @Test
  void requiresIdAndRole() {
    assertThatThrownBy(() -> GymUser.of(null, "Ana", Role.MEMBER, true))
        .isInstanceOf(InvalidValueException.class);
    assertThatThrownBy(() -> GymUser.of(ID, "Ana", null, true))
        .isInstanceOf(InvalidValueException.class);
  }

  @Test
  void updatesProfileKeepingIdentity() {
    GymUser updated =
        GymUser.of(ID, "Ana", Role.MEMBER, true).withProfile("Ana P", Role.STAFF, false);
    assertThat(updated.userId()).isEqualTo(ID);
    assertThat(updated.displayName()).isEqualTo("Ana P");
    assertThat(updated.role()).isEqualTo(Role.STAFF);
    assertThat(updated.active()).isFalse();
  }

  @Test
  void erasedUsersCannotBeUpdatedBackToActiveProfiles() {
    GymUser erased = new GymUser(ID, "Usuario suprimido", Role.MEMBER, false, true);
    assertThatThrownBy(() -> erased.withProfile("Ana", Role.MEMBER, true))
        .isInstanceOf(InvalidValueException.class);
  }
}
