package com.safestep.platform.experimentation.domain.model.commands;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Command to record a batch of usage events sent by an application on behalf of a user.
 *
 * @param username authenticated user that sends the batch
 * @param events events of the batch
 */
public record RecordUsageEventsCommand(String username, List<EventInput> events) {

  /**
   * One event of the batch, as received from the client.
   *
   * @param eventId unique identifier of the event, used to avoid duplicates
   * @param name event name defined in the tracking plan
   * @param userKey pseudonymous key of the user, which must match the authenticated user
   * @param sessionId identifier of the session of use
   * @param platform {@code web} or {@code mobile}
   * @param appVersion version of the application that emits the event
   * @param occurredAt moment of the event
   * @param properties properties of the event
   * @param assignments variant of each active experiment at that moment
   */
  public record EventInput(
      String eventId,
      String name,
      String userKey,
      String sessionId,
      String platform,
      String appVersion,
      Instant occurredAt,
      Map<String, Object> properties,
      Map<String, String> assignments) {}
}
