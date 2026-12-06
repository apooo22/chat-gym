package com.gymchat.adapter.in.rest.integration;

import com.gymchat.application.port.in.SyncGymUserUseCase;
import com.gymchat.application.port.in.SyncGymUserUseCase.SyncGymUserCommand;
import com.gymchat.application.port.in.SyncTrainerRelationshipUseCase;
import com.gymchat.contracts.api.IntegrationsApi;
import com.gymchat.contracts.model.GymUserSync;
import com.gymchat.domain.user.Role;
import com.gymchat.domain.user.UserId;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/** T034: sincronización desde el sistema del gimnasio (R-05), según {@code IntegrationsApi}. */
@RestController
public class IntegrationController implements IntegrationsApi {

  private final SyncGymUserUseCase syncGymUser;
  private final SyncTrainerRelationshipUseCase syncRelationship;

  public IntegrationController(
      SyncGymUserUseCase syncGymUser, SyncTrainerRelationshipUseCase syncRelationship) {
    this.syncGymUser = syncGymUser;
    this.syncRelationship = syncRelationship;
  }

  @Override
  public ResponseEntity<Void> syncGymUser(String userId, GymUserSync body) {
    syncGymUser.sync(
        new SyncGymUserCommand(
            body.getEventId(),
            new UserId(userId),
            body.getDisplayName(),
            Role.valueOf(body.getRole().name()),
            Boolean.TRUE.equals(body.getActive())));
    return ResponseEntity.noContent().build();
  }

  @Override
  public ResponseEntity<Void> activateTrainerRelationship(
      String trainerId, String memberId, UUID eventId) {
    syncRelationship.activate(eventId, new UserId(trainerId), new UserId(memberId));
    return ResponseEntity.noContent().build();
  }

  @Override
  public ResponseEntity<Void> endTrainerRelationship(
      String trainerId, String memberId, UUID eventId) {
    syncRelationship.end(eventId, new UserId(trainerId), new UserId(memberId));
    return ResponseEntity.noContent().build();
  }
}
