package com.gymchat.domain.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.gymchat.domain.shared.InvalidValueException;
import org.junit.jupiter.api.Test;

class RoleTest {

  @Test
  void parsesRoleNamesIgnoringCase() {
    assertThat(Role.parse("member")).isEqualTo(Role.MEMBER);
    assertThat(Role.parse("ADMIN")).isEqualTo(Role.ADMIN);
  }

  @Test
  void rejectsUnknownRoles() {
    assertThatThrownBy(() -> Role.parse("GUEST")).isInstanceOf(InvalidValueException.class);
    assertThatThrownBy(() -> Role.parse(null)).isInstanceOf(InvalidValueException.class);
  }

  @Test
  void onlyStaffAndAdminAreStaffMembers() {
    assertThat(Role.STAFF.isStaffOrAdmin()).isTrue();
    assertThat(Role.ADMIN.isStaffOrAdmin()).isTrue();
    assertThat(Role.MEMBER.isStaffOrAdmin()).isFalse();
    assertThat(Role.TRAINER.isStaffOrAdmin()).isFalse();
  }
}
