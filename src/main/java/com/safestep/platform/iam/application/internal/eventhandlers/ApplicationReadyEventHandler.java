package com.safestep.platform.iam.application.internal.eventhandlers;

import com.safestep.platform.iam.application.commandservices.AdminSeedCommandService;
import com.safestep.platform.iam.application.commandservices.RoleCommandService;
import com.safestep.platform.iam.domain.model.commands.SeedAdminCommand;
import com.safestep.platform.iam.domain.model.commands.SeedRolesCommand;
import java.sql.Timestamp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * Application lifecycle handler that ensures IAM roles are seeded when the application is ready.
 */
@Service
@Slf4j
public class ApplicationReadyEventHandler {
  private final RoleCommandService roleCommandService;
  private final AdminSeedCommandService adminSeedCommandService;

  /** Creates the {@code ApplicationReadyEventHandler} with the collaborators it depends on. */
  public ApplicationReadyEventHandler(
      RoleCommandService roleCommandService, AdminSeedCommandService adminSeedCommandService) {
    this.roleCommandService = roleCommandService;
    this.adminSeedCommandService = adminSeedCommandService;
  }

  /**
   * Handles the Spring application-ready event and triggers role seeding verification.
   *
   * @param event Spring Boot readiness event
   */
  @EventListener
  public void on(ApplicationReadyEvent event) {
    var applicationName = event.getApplicationContext().getId();
    log.info(
        "Starting to verify if roles seeding is needed for {} at {}",
        applicationName,
        currentTimestamp());
    var seedRolesCommand = new SeedRolesCommand();
    roleCommandService.handle(seedRolesCommand);
    log.info(
        "Roles seeding verification finished for {} at {}", applicationName, currentTimestamp());

    adminSeedCommandService.handle(new SeedAdminCommand());
  }

  private Timestamp currentTimestamp() {
    return new Timestamp(System.currentTimeMillis());
  }
}
