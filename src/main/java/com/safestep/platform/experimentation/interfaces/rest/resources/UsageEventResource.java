package com.safestep.platform.experimentation.interfaces.rest.resources;

import java.time.Instant;
import java.util.Map;

/**
 * REST resource of one usage event, as emitted by an application. The fields are validated by the
 * command service against the tracking plan, so an invalid event is reported without discarding
 * the rest of the batch.
 */
public record UsageEventResource(
    String eventId,
    String name,
    String userKey,
    String sessionId,
    String platform,
    String appVersion,
    Instant occurredAt,
    Map<String, Object> properties,
    Map<String, String> assignments) {}
