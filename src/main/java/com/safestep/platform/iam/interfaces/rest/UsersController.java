package com.safestep.platform.iam.interfaces.rest;

import com.safestep.platform.iam.application.commandservices.UserCommandService;
import com.safestep.platform.iam.application.queryservices.UserQueryService;
import com.safestep.platform.iam.domain.model.queries.GetAllUsersQuery;
import com.safestep.platform.iam.domain.model.queries.GetUserByIdQuery;
import com.safestep.platform.iam.interfaces.rest.resources.UpdateUserRolesResource;
import com.safestep.platform.iam.interfaces.rest.resources.UpdateUserStatusResource;
import com.safestep.platform.iam.interfaces.rest.resources.UserResource;
import com.safestep.platform.iam.interfaces.rest.transform.UpdateUserRolesCommandFromResourceAssembler;
import com.safestep.platform.iam.interfaces.rest.transform.UpdateUserStatusCommandFromResourceAssembler;
import com.safestep.platform.iam.interfaces.rest.transform.UserResourceFromEntityAssembler;
import com.safestep.platform.shared.application.services.CurrentUserService;
import com.safestep.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST controller that exposes IAM user resources. */
@RestController
@RequestMapping(value = "/api/v1/users", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Users", description = "User management endpoints")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class UsersController {
  private final UserQueryService userQueryService;
  private final UserCommandService userCommandService;
  private final CurrentUserService currentUserService;

  /** Creates the {@code UsersController} with the collaborators it depends on. */
  public UsersController(
      UserQueryService userQueryService,
      UserCommandService userCommandService,
      CurrentUserService currentUserService) {
    this.userQueryService = userQueryService;
    this.userCommandService = userCommandService;
    this.currentUserService = currentUserService;
  }

  /**
   * Retrieves all users.
   *
   * @return list of user resources
   * @see UserResource
   */
  @GetMapping
  @Operation(
      summary = "Get all users",
      description = "Retrieves a list of all users in the system with their roles.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Users retrieved successfully",
            content =
                @Content(
                    mediaType = "application/json",
                    array = @ArraySchema(schema = @Schema(implementation = UserResource.class)))),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - JWT token required or invalid",
            content = @Content),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - Insufficient permissions",
            content = @Content)
      })
  public ResponseEntity<List<UserResource>> getAllUsers() {
    var getAllUsersQuery = new GetAllUsersQuery();
    var users = userQueryService.handle(getAllUsersQuery);
    var userResources =
        users.stream().map(UserResourceFromEntityAssembler::toResourceFromEntity).toList();
    return ResponseEntity.ok(userResources);
  }

  /**
   * Retrieves a user by identifier.
   *
   * @param userId user identifier
   * @return user resource when found
   * @see UserResource
   */
  @GetMapping(value = "/{userId}")
  @Operation(
      summary = "Get user by ID",
      description = "Retrieves a specific user's information by unique identifier.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "User retrieved successfully",
            content = @Content(schema = @Schema(implementation = UserResource.class))),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - JWT token required or invalid",
            content = @Content),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - Insufficient permissions",
            content = @Content),
        @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
      })
  public ResponseEntity<UserResource> getUserById(
      @PathVariable
          @Parameter(description = "Unique user identifier", example = "1", required = true)
          Long userId) {
    var getUserByIdQuery = new GetUserByIdQuery(userId);
    var user = userQueryService.handle(getUserByIdQuery);
    if (user.isEmpty()) {
      return ResponseEntity.notFound().build();
    }
    var userResource = UserResourceFromEntityAssembler.toResourceFromEntity(user.get());
    return ResponseEntity.ok(userResource);
  }

  /** Update user account status. */
  @PutMapping(value = "/{userId}/status")
  @Operation(
      summary = "Update user account status",
      description = "Updates Spring Security account status flags. Requires ROLE_ADMIN.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "User status updated",
            content = @Content(schema = @Schema(implementation = UserResource.class))),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - JWT token required or invalid",
            content = @Content),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - Admin role required",
            content = @Content),
        @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
      })
  public ResponseEntity<Object> updateUserStatus(
      @PathVariable
          @Parameter(description = "Unique user identifier", example = "1", required = true)
          Long userId,
      @Valid @RequestBody UpdateUserStatusResource resource) {
    var command =
        UpdateUserStatusCommandFromResourceAssembler.toCommandFromResource(userId, resource);
    var result = userCommandService.handle(command);
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result, UserResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.OK);
  }

  /** Update user roles. */
  @PutMapping(value = "/{userId}/roles")
  @Operation(
      summary = "Update user roles",
      description =
          "Replaces the roles assigned to a user. Requires ROLE_ADMIN. Admins cannot remove their"
              + " own ROLE_ADMIN role, and the system must always keep at least one admin.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "User roles updated",
            content = @Content(schema = @Schema(implementation = UserResource.class))),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized - JWT token required or invalid",
            content = @Content),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - Admin role required",
            content = @Content),
        @ApiResponse(
            responseCode = "404",
            description = "User or role not found",
            content = @Content),
        @ApiResponse(
            responseCode = "422",
            description = "Business rule violation - self role removal or last admin removal",
            content = @Content)
      })
  public ResponseEntity<Object> updateUserRoles(
      @PathVariable
          @Parameter(description = "Unique user identifier", example = "1", required = true)
          Long userId,
      @Valid @RequestBody UpdateUserRolesResource resource) {
    var command =
        UpdateUserRolesCommandFromResourceAssembler.toCommandFromResource(
            userId, currentUserService.username(), resource);
    var result = userCommandService.handle(command);
    return ResponseEntityAssembler.toResponseEntityFromResult(
        result, UserResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.OK);
  }
}
