package com.safestep.platform.simulation.interfaces.rest;

import com.safestep.platform.shared.application.result.ApplicationError;
import com.safestep.platform.shared.application.result.Result;
import com.safestep.platform.shared.application.services.CurrentUserService;
import com.safestep.platform.shared.interfaces.rest.transform.ErrorResponseAssembler;
import com.safestep.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import com.safestep.platform.simulation.application.commandservices.SimulationAttemptCommandService;
import com.safestep.platform.simulation.application.commandservices.SimulationCommandService;
import com.safestep.platform.simulation.application.queryservices.SimulationQueryService;
import com.safestep.platform.simulation.domain.model.commands.CreateSimulationCommand;
import com.safestep.platform.simulation.domain.model.commands.DeleteSimulationCommand;
import com.safestep.platform.simulation.domain.model.commands.UpdateSimulationCommand;
import com.safestep.platform.simulation.domain.model.queries.GetAllSimulationsQuery;
import com.safestep.platform.simulation.domain.model.queries.GetAttemptsByUsernameQuery;
import com.safestep.platform.simulation.domain.model.queries.GetSimulationBySlugQuery;
import com.safestep.platform.simulation.interfaces.rest.resources.CreateAttemptResource;
import com.safestep.platform.simulation.interfaces.rest.resources.SimulationAttemptResource;
import com.safestep.platform.simulation.interfaces.rest.resources.SimulationResource;
import com.safestep.platform.simulation.interfaces.rest.transform.SimulationResourceAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST controller that exposes the simulations endpoints. */
@RestController
@RequestMapping(value = "/api/v1/simulations", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Medical Simulations", description = "Medical simulation catalog and attempt endpoints")
public class SimulationsController {

  private final SimulationQueryService simulationQueryService;
  private final SimulationCommandService simulationCommandService;
  private final SimulationAttemptCommandService simulationAttemptCommandService;
  private final CurrentUserService currentUserService;

  /** Creates the {@code SimulationsController} with the collaborators it depends on. */
  public SimulationsController(
      SimulationQueryService simulationQueryService,
      SimulationCommandService simulationCommandService,
      SimulationAttemptCommandService simulationAttemptCommandService,
      CurrentUserService currentUserService) {
    this.simulationQueryService = simulationQueryService;
    this.simulationCommandService = simulationCommandService;
    this.simulationAttemptCommandService = simulationAttemptCommandService;
    this.currentUserService = currentUserService;
  }

  @GetMapping
  @Operation(summary = "Get all medical simulations")
  public ResponseEntity<List<SimulationResource>> getAllSimulations() {
    return ResponseEntity.ok(
        simulationQueryService.handle(new GetAllSimulationsQuery()).stream()
            .map(SimulationResourceAssembler::toResource)
            .toList());
  }

  /** Get medical simulation by identifier. */
  @GetMapping("/{simulationId}")
  @Operation(summary = "Get medical simulation by identifier")
  @ApiResponse(
      responseCode = "200",
      description = "Simulation found",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = SimulationResource.class)))
  @ApiResponse(responseCode = "404", description = "Simulation not found")
  public ResponseEntity<Object> getSimulationById(@PathVariable String simulationId) {
    return simulationQueryService
        .handle(new GetSimulationBySlugQuery(simulationId))
        .<ResponseEntity<Object>>map(
            value -> ResponseEntity.ok(SimulationResourceAssembler.toResource(value)))
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

  /** Create medical simulation. */
  @PostMapping
  @PreAuthorize("hasAuthority('ROLE_ADMIN')")
  @Operation(summary = "Create medical simulation")
  @ApiResponse(
      responseCode = "201",
      description = "Simulation created",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = SimulationResource.class)))
  public ResponseEntity<Object> createSimulation(@Valid @RequestBody SimulationResource resource) {
    var result =
        simulationCommandService.handle(
            new CreateSimulationCommand(SimulationResourceAssembler.toSimulation(resource)));
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result, SimulationResourceAssembler::toResource, HttpStatus.CREATED);
  }

  /** Update medical simulation. */
  @PutMapping("/{simulationId}")
  @PreAuthorize("hasAuthority('ROLE_ADMIN')")
  @Operation(summary = "Update medical simulation")
  @ApiResponse(
      responseCode = "200",
      description = "Simulation updated",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = SimulationResource.class)))
  public ResponseEntity<Object> updateSimulation(
      @PathVariable String simulationId, @Valid @RequestBody SimulationResource resource) {
    var result =
        simulationCommandService.handle(
            new UpdateSimulationCommand(
                simulationId, SimulationResourceAssembler.toSimulation(resource)));
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result, SimulationResourceAssembler::toResource, HttpStatus.OK);
  }

  /** Delete medical simulation. */
  @DeleteMapping({"/{simulationId}", "/"})
  @PreAuthorize("hasAuthority('ROLE_ADMIN')")
  @Operation(summary = "Delete medical simulation")
  @ApiResponse(responseCode = "204", description = "Simulation deleted")
  public ResponseEntity<Object> deleteSimulation(
      @PathVariable(required = false) String simulationId) {
    return noContentFromResult(
        simulationCommandService.handle(
            new DeleteSimulationCommand(simulationId == null ? "" : simulationId)));
  }

  /** Create a medical simulation attempt. */
  @PostMapping("/{simulationId}/attempts")
  @Operation(summary = "Create a medical simulation attempt")
  @ApiResponse(
      responseCode = "201",
      description = "Attempt registered",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = SimulationAttemptResource.class)))
  public ResponseEntity<Object> createAttempt(
      @PathVariable String simulationId, @Valid @RequestBody CreateAttemptResource resource) {
    var result =
        simulationAttemptCommandService.handle(
            SimulationResourceAssembler.toCommand(
                simulationId, currentUserService.username(), resource));
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result,
        SimulationResourceAssembler::toResource,
        org.springframework.http.HttpStatus.CREATED);
  }

  @GetMapping("/attempts/me")
  @Operation(summary = "Get current user simulation attempts")
  @ApiResponse(
      responseCode = "200",
      description = "Simulation attempts of the current user",
      content =
          @Content(
              mediaType = "application/json",
              array =
                  @ArraySchema(schema = @Schema(implementation = SimulationAttemptResource.class))))
  public ResponseEntity<Object> getMyAttempts() {
    return ResponseEntity.ok(
        simulationQueryService
            .handle(new GetAttemptsByUsernameQuery(currentUserService.username()))
            .stream()
            .map(SimulationResourceAssembler::toResource)
            .toList());
  }

  private ResponseEntity<Object> noContentFromResult(Result<String, ApplicationError> result) {
    return switch (result) {
      case Result.Success<String, ApplicationError> ignored -> ResponseEntity.noContent().build();
      case Result.Failure<String, ApplicationError> failure ->
          ErrorResponseAssembler.toErrorResponseFromApplicationError(failure.error());
    };
  }
}
