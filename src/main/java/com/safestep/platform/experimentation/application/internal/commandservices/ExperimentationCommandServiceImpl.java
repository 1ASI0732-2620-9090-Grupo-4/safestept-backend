package com.safestep.platform.experimentation.application.internal.commandservices;

import com.safestep.platform.experimentation.application.commandservices.ExperimentationCommandService;
import com.safestep.platform.experimentation.application.internal.domainservices.ExperimentCatalog;
import com.safestep.platform.experimentation.application.internal.domainservices.UserKeyService;
import com.safestep.platform.experimentation.application.internal.domainservices.VariantAssigner;
import com.safestep.platform.experimentation.domain.model.aggregates.ExitFeedback;
import com.safestep.platform.experimentation.domain.model.aggregates.ExperimentAssignment;
import com.safestep.platform.experimentation.domain.model.aggregates.UsageEvent;
import com.safestep.platform.experimentation.domain.model.commands.AssignExperimentsCommand;
import com.safestep.platform.experimentation.domain.model.commands.RecordUsageEventsCommand;
import com.safestep.platform.experimentation.domain.model.commands.RecordUsageEventsCommand.EventInput;
import com.safestep.platform.experimentation.domain.model.valueobjects.ExperimentDefinition;
import com.safestep.platform.experimentation.domain.model.valueobjects.ExperimentValueObjects.RecordResult;
import com.safestep.platform.experimentation.domain.model.valueobjects.ExperimentValueObjects.RejectedEvent;
import com.safestep.platform.experimentation.domain.model.valueobjects.ExperimentValueObjects.UserExperiments;
import com.safestep.platform.experimentation.domain.model.valueobjects.UsageEventCatalog;
import com.safestep.platform.experimentation.domain.repositories.ExitFeedbackRepository;
import com.safestep.platform.experimentation.domain.repositories.ExperimentAssignmentRepository;
import com.safestep.platform.experimentation.domain.repositories.UsageEventRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/** Implementation of {@link ExperimentationCommandService}. */
@Service
public class ExperimentationCommandServiceImpl implements ExperimentationCommandService {
  private static final Set<String> PLATFORMS = Set.of("web", "mobile");
  private static final int MAX_FREE_TEXT = 500;

  private final UsageEventRepository events;
  private final ExitFeedbackRepository feedbacks;
  private final ExperimentAssignmentRepository assignments;
  private final ExperimentCatalog catalog;
  private final UserKeyService userKeys;
  private final ObjectMapper mapper;

  /** Creates the service with the collaborators it depends on. */
  public ExperimentationCommandServiceImpl(
      UsageEventRepository events,
      ExitFeedbackRepository feedbacks,
      ExperimentAssignmentRepository assignments,
      ExperimentCatalog catalog,
      UserKeyService userKeys,
      ObjectMapper mapper) {
    this.events = events;
    this.feedbacks = feedbacks;
    this.assignments = assignments;
    this.catalog = catalog;
    this.userKeys = userKeys;
    this.mapper = mapper;
  }

  /**
   * Validates and stores a batch of usage events; an invalid event does not affect the others.
   * When the experiments are switched off nothing is stored.
   */
  @Transactional
  @Override
  public RecordResult handle(RecordUsageEventsCommand command) {
    if (!catalog.enabled()) {
      return new RecordResult(0, 0, List.of());
    }
    var expectedKey = userKeys.keyFor(command.username());
    int accepted = 0;
    int duplicates = 0;
    List<RejectedEvent> rejected = new ArrayList<>();
    for (EventInput input : command.events()) {
      var problem = validate(input, expectedKey);
      if (problem != null) {
        rejected.add(new RejectedEvent(input == null ? null : input.eventId(), problem));
      } else if (events.existsByEventId(input.eventId())) {
        duplicates++;
      } else {
        store(input);
        accepted++;
      }
    }
    return new RecordResult(accepted, duplicates, rejected);
  }

  /** Returns the variants of the active experiments of a user, recording the new ones. */
  @Transactional
  @Override
  public UserExperiments handle(AssignExperimentsCommand command) {
    var userKey = userKeys.keyFor(command.username());
    Map<String, String> variants = new LinkedHashMap<>();
    Map<String, Boolean> active = new LinkedHashMap<>();
    for (ExperimentDefinition experiment : catalog.all()) {
      active.put(experiment.name(), experiment.active());
      variants.put(
          experiment.name(),
          command.eligible() && experiment.active()
              ? variantOf(userKey, experiment)
              : experiment.standardVariant());
    }
    return new UserExperiments(userKey, variants, active);
  }

  private String variantOf(String userKey, ExperimentDefinition experiment) {
    var stored = assignments.findByUserKeyAndExperiment(userKey, experiment.name());
    if (stored.isPresent()) {
      return stored.get().getVariant();
    }
    var variant = VariantAssigner.variantFor(userKey, experiment);
    try {
      assignments.save(
          new ExperimentAssignment(null, userKey, experiment.name(), variant, Instant.now()));
    } catch (DataIntegrityViolationException e) {
      return assignments
          .findByUserKeyAndExperiment(userKey, experiment.name())
          .map(ExperimentAssignment::getVariant)
          .orElse(variant);
    }
    return variant;
  }

  private String validate(EventInput input, String expectedKey) {
    if (input == null || isBlank(input.eventId())) {
      return "missing-event-id";
    }
    if (!UsageEventCatalog.isKnown(input.name())) {
      return "unknown-event";
    }
    if (isBlank(input.userKey())) {
      return "missing-user-key";
    }
    if (!input.userKey().equals(expectedKey)) {
      return "user-key-mismatch";
    }
    if (isBlank(input.sessionId())) {
      return "missing-session";
    }
    if (input.platform() == null || !PLATFORMS.contains(input.platform())) {
      return "invalid-platform";
    }
    if (input.occurredAt() == null) {
      return "missing-occurred-at";
    }
    return validateProperties(input);
  }

  private String validateProperties(EventInput input) {
    var properties = input.properties() == null ? Map.<String, Object>of() : input.properties();
    if (!UsageEventCatalog.allowedProperties(input.name()).containsAll(properties.keySet())) {
      return "invalid-properties";
    }
    if (UsageEventCatalog.EXIT_REASON.equals(input.name())
        && !UsageEventCatalog.EXIT_REASONS.contains(String.valueOf(properties.get("reason")))) {
      return "invalid-reason";
    }
    return null;
  }

  private void store(EventInput input) {
    Map<String, Object> properties = new LinkedHashMap<>();
    if (input.properties() != null) {
      properties.putAll(input.properties());
    }
    if (UsageEventCatalog.EXIT_REASON.equals(input.name())) {
      storeFreeText(input, properties);
    }
    var assignmentsJson = mapper.writeValueAsString(orEmpty(input.assignments()));
    events.save(
        new UsageEvent(
            null,
            input.eventId(),
            input.name(),
            input.userKey(),
            input.sessionId(),
            input.platform(),
            input.appVersion(),
            input.occurredAt(),
            mapper.writeValueAsString(properties),
            assignmentsJson));
  }

  /** Moves the free text out of the event, so the event log never holds it. */
  private void storeFreeText(EventInput input, Map<String, Object> properties) {
    var text = properties.remove(UsageEventCatalog.FREE_TEXT);
    if (text instanceof String value && !value.isBlank()) {
      var trimmed = value.strip();
      var limited =
          trimmed.length() > MAX_FREE_TEXT ? trimmed.substring(0, MAX_FREE_TEXT) : trimmed;
      Integer step =
          properties.get("stepIndex") instanceof Number n ? Integer.valueOf(n.intValue()) : null;
      feedbacks.save(
          new ExitFeedback(
              null,
              input.userKey(),
              String.valueOf(properties.get("reason")),
              step,
              limited,
              input.occurredAt()));
      properties.put("hasFreeText", Boolean.TRUE);
    }
  }

  private static Map<String, String> orEmpty(Map<String, String> value) {
    return value == null ? Map.of() : value;
  }

  private static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }
}
