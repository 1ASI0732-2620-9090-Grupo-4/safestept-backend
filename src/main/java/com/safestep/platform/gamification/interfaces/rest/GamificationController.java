package com.safestep.platform.gamification.interfaces.rest;

import com.safestep.platform.gamification.application.commandservices.GamificationCommandService;
import com.safestep.platform.gamification.application.queryservices.GamificationQueryService;
import com.safestep.platform.gamification.domain.model.commands.CreateBadgeCommand;
import com.safestep.platform.gamification.domain.model.commands.CreateMissionCommand;
import com.safestep.platform.gamification.domain.model.commands.DeleteBadgeCommand;
import com.safestep.platform.gamification.domain.model.commands.DeleteMissionCommand;
import com.safestep.platform.gamification.domain.model.commands.UpdateBadgeCommand;
import com.safestep.platform.gamification.domain.model.commands.UpdateMissionCommand;
import com.safestep.platform.gamification.domain.model.queries.GetBadgesQuery;
import com.safestep.platform.gamification.domain.model.queries.GetCoinTransactionsQuery;
import com.safestep.platform.gamification.domain.model.queries.GetLeaderboardQuery;
import com.safestep.platform.gamification.domain.model.queries.GetMissionProgressQuery;
import com.safestep.platform.gamification.domain.model.queries.GetMissionsQuery;
import com.safestep.platform.gamification.domain.model.queries.GetSummaryQuery;
import com.safestep.platform.gamification.domain.model.queries.GetUnlockedBadgeIdsQuery;
import com.safestep.platform.gamification.interfaces.rest.resources.BadgeResource;
import com.safestep.platform.gamification.interfaces.rest.resources.CoinTransactionResource;
import com.safestep.platform.gamification.interfaces.rest.resources.LeaderboardResource;
import com.safestep.platform.gamification.interfaces.rest.resources.MissionResource;
import com.safestep.platform.gamification.interfaces.rest.resources.SummaryResource;
import com.safestep.platform.gamification.interfaces.rest.transform.GamificationResourceAssembler;
import com.safestep.platform.shared.application.result.ApplicationError;
import com.safestep.platform.shared.application.result.Result;
import com.safestep.platform.shared.application.services.CurrentUserService;
import com.safestep.platform.shared.interfaces.rest.transform.ErrorResponseAssembler;
import com.safestep.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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

/** REST controller that exposes the gamification endpoints. */
@RestController
@RequestMapping(value = "/api/v1/gamification", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Gamification", description = "XP, coins, missions, badges and leaderboard endpoints")
public class GamificationController {

  private final GamificationQueryService gamificationQueryService;
  private final GamificationCommandService gamificationCommandService;
  private final CurrentUserService currentUserService;

  /** Creates the {@code GamificationController} with the collaborators it depends on. */
  public GamificationController(
      GamificationQueryService gamificationQueryService,
      GamificationCommandService gamificationCommandService,
      CurrentUserService currentUserService) {
    this.gamificationQueryService = gamificationQueryService;
    this.gamificationCommandService = gamificationCommandService;
    this.currentUserService = currentUserService;
  }

  @GetMapping("/summary/me")
  @Operation(summary = "Get current user gamification summary")
  @ApiResponse(
      responseCode = "200",
      description = "Gamification summary of the current user",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = SummaryResource.class)))
  public ResponseEntity<Object> getMySummary() {
    return ResponseEntity.ok(
        GamificationResourceAssembler.toResource(
            gamificationQueryService.handle(new GetSummaryQuery(currentUserService.username()))));
  }

  /** Get available missions. */
  @GetMapping("/missions")
  @Operation(summary = "Get available missions")
  @ApiResponse(
      responseCode = "200",
      description = "Available missions with the progress of the current user",
      content =
          @Content(
              mediaType = "application/json",
              array = @ArraySchema(schema = @Schema(implementation = MissionResource.class))))
  public ResponseEntity<Object> getMissions() {
    var username = currentUserService.username();
    return ResponseEntity.ok(
        gamificationQueryService.handle(new GetMissionsQuery()).stream()
            .map(
                m ->
                    GamificationResourceAssembler.toResource(
                        m,
                        gamificationQueryService.handle(
                            new GetMissionProgressQuery(username, m.getExternalId()))))
            .toList());
  }

  /** Create mission. */
  @PostMapping("/missions")
  @PreAuthorize("hasAuthority('ROLE_ADMIN')")
  @Operation(summary = "Create mission")
  @ApiResponse(
      responseCode = "201",
      description = "Mission created",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = MissionResource.class)))
  public ResponseEntity<Object> createMission(@Valid @RequestBody MissionResource payload) {
    var result =
        gamificationCommandService.handle(
            new CreateMissionCommand(GamificationResourceAssembler.toMission(payload)));
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result,
        mission -> GamificationResourceAssembler.toResource(mission, 0),
        HttpStatus.CREATED);
  }

  /** Update mission. */
  @PutMapping("/missions/{missionId}")
  @PreAuthorize("hasAuthority('ROLE_ADMIN')")
  @Operation(summary = "Update mission")
  @ApiResponse(
      responseCode = "200",
      description = "Mission updated",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = MissionResource.class)))
  public ResponseEntity<Object> updateMission(
      @PathVariable String missionId, @Valid @RequestBody MissionResource payload) {
    var result =
        gamificationCommandService.handle(
            new UpdateMissionCommand(missionId, GamificationResourceAssembler.toMission(payload)));
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result, mission -> GamificationResourceAssembler.toResource(mission, 0), HttpStatus.OK);
  }

  /** Delete mission. */
  @DeleteMapping({"/missions/{missionId}", "/missions/"})
  @PreAuthorize("hasAuthority('ROLE_ADMIN')")
  @Operation(summary = "Delete mission")
  @ApiResponse(responseCode = "204", description = "Mission deleted")
  public ResponseEntity<Object> deleteMission(@PathVariable(required = false) String missionId) {
    return noContentFromResult(
        gamificationCommandService.handle(
            new DeleteMissionCommand(missionId == null ? "" : missionId)));
  }

  /** Get current user badges. */
  @GetMapping("/badges/me")
  @Operation(summary = "Get current user badges")
  @ApiResponse(
      responseCode = "200",
      description = "Badges with their unlocked state for the current user",
      content =
          @Content(
              mediaType = "application/json",
              array = @ArraySchema(schema = @Schema(implementation = BadgeResource.class))))
  public ResponseEntity<Object> getMyBadges() {
    var username = currentUserService.username();
    var unlocked = gamificationQueryService.handle(new GetUnlockedBadgeIdsQuery(username));
    return ResponseEntity.ok(
        gamificationQueryService.handle(new GetBadgesQuery(username)).stream()
            .map(
                b ->
                    GamificationResourceAssembler.toResource(
                        b, unlocked.contains(b.getExternalId())))
            .toList());
  }

  /** Create badge. */
  @PostMapping({"/badges", "/badges/me"})
  @PreAuthorize("hasAuthority('ROLE_ADMIN')")
  @Operation(summary = "Create badge")
  @ApiResponse(
      responseCode = "201",
      description = "Badge created",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = BadgeResource.class)))
  public ResponseEntity<Object> createBadge(@Valid @RequestBody BadgeResource payload) {
    var result =
        gamificationCommandService.handle(
            new CreateBadgeCommand(GamificationResourceAssembler.toBadge(payload)));
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result,
        badge -> GamificationResourceAssembler.toResource(badge, false),
        HttpStatus.CREATED);
  }

  /** Update badge. */
  @PutMapping({"/badges/{badgeId}", "/badges/me/{badgeId}"})
  @PreAuthorize("hasAuthority('ROLE_ADMIN')")
  @Operation(summary = "Update badge")
  @ApiResponse(
      responseCode = "200",
      description = "Badge updated",
      content =
          @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = BadgeResource.class)))
  public ResponseEntity<Object> updateBadge(
      @PathVariable String badgeId, @Valid @RequestBody BadgeResource payload) {
    var result =
        gamificationCommandService.handle(
            new UpdateBadgeCommand(badgeId, GamificationResourceAssembler.toBadge(payload)));
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result, badge -> GamificationResourceAssembler.toResource(badge, false), HttpStatus.OK);
  }

  /** Delete badge. */
  @DeleteMapping({"/badges/{badgeId}", "/badges/me/{badgeId}", "/badges/", "/badges/me/"})
  @PreAuthorize("hasAuthority('ROLE_ADMIN')")
  @Operation(summary = "Delete badge")
  @ApiResponse(responseCode = "204", description = "Badge deleted")
  public ResponseEntity<Object> deleteBadge(@PathVariable(required = false) String badgeId) {
    return noContentFromResult(
        gamificationCommandService.handle(new DeleteBadgeCommand(badgeId == null ? "" : badgeId)));
  }

  /** Get SafeStep leaderboard. */
  @GetMapping("/leaderboard")
  @Operation(summary = "Get SafeStep leaderboard")
  @ApiResponse(
      responseCode = "200",
      description = "Leaderboard ordered by position",
      content =
          @Content(
              mediaType = "application/json",
              array = @ArraySchema(schema = @Schema(implementation = LeaderboardResource.class))))
  public ResponseEntity<Object> getLeaderboard() {
    var players = gamificationQueryService.handle(new GetLeaderboardQuery());
    var resources =
        java.util.stream.IntStream.range(0, players.size())
            .mapToObj(
                index -> GamificationResourceAssembler.toResource(players.get(index), index + 1))
            .toList();
    return ResponseEntity.ok(resources);
  }

  @GetMapping("/coin-transactions/me")
  @Operation(summary = "Get current user coin transactions")
  @ApiResponse(
      responseCode = "200",
      description = "SafeCoin transactions of the current user",
      content =
          @Content(
              mediaType = "application/json",
              array =
                  @ArraySchema(schema = @Schema(implementation = CoinTransactionResource.class))))
  public ResponseEntity<Object> getMyCoinTransactions() {
    return ResponseEntity.ok(
        gamificationQueryService
            .handle(new GetCoinTransactionsQuery(currentUserService.username()))
            .stream()
            .map(GamificationResourceAssembler::toResource)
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
