package com.safestep.platform.experimentation.interfaces.rest;

import com.safestep.platform.experimentation.application.commandservices.ExperimentationCommandService;
import com.safestep.platform.experimentation.application.queryservices.ExperimentationQueryService;
import com.safestep.platform.experimentation.domain.model.commands.AssignExperimentsCommand;
import com.safestep.platform.experimentation.domain.model.queries.GetExperimentProgressQuery;
import com.safestep.platform.experimentation.domain.model.valueobjects.ExperimentValueObjects.ExperimentProgress;
import com.safestep.platform.experimentation.domain.model.valueobjects.ExperimentValueObjects.UserExperiments;
import com.safestep.platform.shared.application.services.CurrentUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST controller that exposes the variants of the experiments and their collection progress. */
@RestController
@RequestMapping(value = "/api/v1/experiments", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Experiments", description = "Usage events and variants of the experiments")
public class ExperimentsController {
  private final ExperimentationCommandService commands;
  private final ExperimentationQueryService queries;
  private final CurrentUserService currentUserService;

  /** Creates the controller with the collaborators it depends on. */
  public ExperimentsController(
      ExperimentationCommandService commands,
      ExperimentationQueryService queries,
      CurrentUserService currentUserService) {
    this.commands = commands;
    this.queries = queries;
    this.currentUserService = currentUserService;
  }

  /** Returns the pseudonymous key and the variants of the current user. */
  @GetMapping("/me")
  @Operation(
      summary = "Get the experiment variants of the current user",
      description =
          "Returns the pseudonymous user key and the variant of every experiment. Administrators "
              + "always receive the standard experience.")
  @ApiResponse(
      responseCode = "200",
      description = "Variants of the current user",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = UserExperiments.class)))
  public ResponseEntity<Object> getMyExperiments() {
    return ResponseEntity.ok(
        commands.handle(
            new AssignExperimentsCommand(
                currentUserService.username(), !currentUserService.isAdmin())));
  }

  /** Returns how many users each variant has, never any outcome. */
  @GetMapping("/progress")
  @PreAuthorize("hasAuthority('ROLE_ADMIN')")
  @Operation(
      summary = "Get the collection progress of the experiments",
      description =
          "Administrator only. Returns the number of users per variant and the share of the "
              + "planned sample, without outcomes or comparisons between variants.")
  @ApiResponse(
      responseCode = "200",
      description = "Collection progress of each experiment",
      content =
          @Content(
              mediaType = "application/json",
              array = @ArraySchema(schema = @Schema(implementation = ExperimentProgress.class))))
  public ResponseEntity<Object> getProgress() {
    return ResponseEntity.ok(queries.handle(new GetExperimentProgressQuery()));
  }
}
