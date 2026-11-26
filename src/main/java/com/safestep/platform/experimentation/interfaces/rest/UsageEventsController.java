package com.safestep.platform.experimentation.interfaces.rest;

import com.safestep.platform.experimentation.application.commandservices.ExperimentationCommandService;
import com.safestep.platform.experimentation.domain.model.commands.RecordUsageEventsCommand;
import com.safestep.platform.experimentation.domain.model.commands.RecordUsageEventsCommand.EventInput;
import com.safestep.platform.experimentation.domain.model.valueobjects.ExperimentValueObjects.RecordResult;
import com.safestep.platform.experimentation.interfaces.rest.resources.UsageEventBatchResource;
import com.safestep.platform.shared.application.services.CurrentUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST controller that receives the usage events captured for the experiments. */
@RestController
@RequestMapping(
    value = "/api/v1/analytics/events",
    produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Experiments", description = "Usage events and variants of the experiments")
public class UsageEventsController {
  private final ExperimentationCommandService commands;
  private final CurrentUserService currentUserService;

  /** Creates the controller with the collaborators it depends on. */
  public UsageEventsController(
      ExperimentationCommandService commands, CurrentUserService currentUserService) {
    this.commands = commands;
    this.currentUserService = currentUserService;
  }

  /** Receives a batch of usage events and stores the valid ones. */
  @PostMapping
  @Operation(
      summary = "Record a batch of usage events",
      description =
          "Stores the events defined in the tracking plan. Invalid events are reported in the "
              + "response without affecting the rest of the batch; repeated eventId values are "
              + "ignored.")
  @ApiResponse(
      responseCode = "200",
      description = "Counts of accepted, duplicated and rejected events",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = RecordResult.class)))
  public ResponseEntity<Object> record(@Valid @RequestBody UsageEventBatchResource batch) {
    var inputs =
        batch.events().stream()
            .map(
                e ->
                    e == null
                        ? null
                        : new EventInput(
                            e.eventId(),
                            e.name(),
                            e.userKey(),
                            e.sessionId(),
                            e.platform(),
                            e.appVersion(),
                            e.occurredAt(),
                            e.properties(),
                            e.assignments()))
            .toList();
    return ResponseEntity.ok(
        commands.handle(new RecordUsageEventsCommand(currentUserService.username(), inputs)));
  }
}
