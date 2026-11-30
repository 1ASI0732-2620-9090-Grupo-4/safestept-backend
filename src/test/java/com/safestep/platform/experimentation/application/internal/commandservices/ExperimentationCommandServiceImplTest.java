package com.safestep.platform.experimentation.application.internal.commandservices;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.safestep.platform.experimentation.application.internal.domainservices.ExperimentCatalog;
import com.safestep.platform.experimentation.application.internal.domainservices.UserKeyService;
import com.safestep.platform.experimentation.domain.model.aggregates.ExitFeedback;
import com.safestep.platform.experimentation.domain.model.aggregates.ExperimentAssignment;
import com.safestep.platform.experimentation.domain.model.aggregates.UsageEvent;
import com.safestep.platform.experimentation.domain.model.commands.AssignExperimentsCommand;
import com.safestep.platform.experimentation.domain.model.commands.RecordUsageEventsCommand;
import com.safestep.platform.experimentation.domain.model.commands.RecordUsageEventsCommand.EventInput;
import com.safestep.platform.experimentation.domain.repositories.ExitFeedbackRepository;
import com.safestep.platform.experimentation.domain.repositories.ExperimentAssignmentRepository;
import com.safestep.platform.experimentation.domain.repositories.UsageEventRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

@ExtendWith(MockitoExtension.class)
class ExperimentationCommandServiceImplTest {

    private static final Instant NOW = Instant.parse("2026-11-27T15:00:00Z");

    @Mock
    private UsageEventRepository events;
    @Mock
    private ExitFeedbackRepository feedbacks;
    @Mock
    private ExperimentAssignmentRepository assignments;

    private final UserKeyService userKeys = new UserKeyService("test-salt");
    private ExperimentationCommandServiceImpl service;
    private String key;

    @BeforeEach
    void setUp() {
        service = new ExperimentationCommandServiceImpl(events, feedbacks, assignments,
                new ExperimentCatalog(true, true), userKeys, JsonMapper.builder().build());
        key = userKeys.keyFor("ana");
    }

    private EventInput event(String id, String name, String userKey, Map<String, Object> properties) {
        return new EventInput(id, name, userKey, "ses-1", "web", "1.0.0", NOW, properties, Map.of("welcome-guide", "B"));
    }

    private RecordUsageEventsCommand batch(EventInput... inputs) {
        return new RecordUsageEventsCommand("ana", List.of(inputs));
    }

    @Test
    @DisplayName("With the general switch off nothing is stored and no experiment is active")
    void generalSwitchOffRecordsNothing() {
        var off = new ExperimentationCommandServiceImpl(events, feedbacks, assignments,
                new ExperimentCatalog(false, true, true), userKeys, JsonMapper.builder().build());

        var recorded = off.handle(batch(event("e1", "welcome_guide_viewed", key, Map.of())));
        var variants = off.handle(new AssignExperimentsCommand("ana", true));

        assertEquals(0, recorded.accepted());
        assertEquals(0, recorded.duplicates());
        assertTrue(recorded.rejected().isEmpty());
        verify(events, never()).save(any());
        assertFalse(variants.active().get("welcome-guide"));
        assertFalse(variants.active().get("coupon-price"));
        assertEquals("A", variants.assignments().get("welcome-guide"));
        verify(assignments, never()).save(any());
    }

    @Test
    @DisplayName("A valid batch is stored and counted")
    void storesValidEvents() {
        var result = service.handle(batch(
                event("e1", "welcome_guide_viewed", key, Map.of()),
                event("e2", "coupon_viewed", key, Map.of("balance", 120))));

        assertEquals(2, result.accepted());
        assertEquals(0, result.duplicates());
        assertTrue(result.rejected().isEmpty());
        verify(events, org.mockito.Mockito.times(2)).save(any(UsageEvent.class));
    }

    @Test
    @DisplayName("A repeated eventId is not stored twice")
    void ignoresDuplicates() {
        when(events.existsByEventId("e1")).thenReturn(true);

        var result = service.handle(batch(event("e1", "welcome_guide_viewed", key, Map.of())));

        assertEquals(0, result.accepted());
        assertEquals(1, result.duplicates());
        verify(events, never()).save(any());
    }

    @Test
    @DisplayName("An invalid event is rejected without affecting the others")
    void rejectsInvalidEventsOnly() {
        var result = service.handle(batch(
                event("e1", "unknown_event", key, Map.of()),
                event("e2", "coupon_viewed", "someone-else", Map.of()),
                event("e3", "coupon_viewed", key, Map.of("email", "ana@example.com")),
                event("e4", "coupon_viewed", key, Map.of("balance", 50))));

        assertEquals(1, result.accepted());
        assertEquals(List.of("unknown-event", "user-key-mismatch", "invalid-properties"),
                result.rejected().stream().map(r -> r.reason()).toList());
    }

    @Test
    @DisplayName("An event without user key, event id, session or valid platform is rejected")
    void rejectsMissingFields() {
        var noKey = event("e1", "coupon_viewed", " ", Map.of());
        var noId = event(null, "coupon_viewed", key, Map.of());
        var noSession = new EventInput("e3", "coupon_viewed", key, null, "web", "1", NOW, Map.of(), Map.of());
        var badPlatform = new EventInput("e4", "coupon_viewed", key, "s", "tv", "1", NOW, Map.of(), Map.of());
        var noTime = new EventInput("e5", "coupon_viewed", key, "s", "web", "1", null, Map.of(), Map.of());

        var result = service.handle(batch(noKey, noId, noSession, badPlatform, noTime));

        assertEquals(0, result.accepted());
        assertEquals(List.of("missing-user-key", "missing-event-id", "missing-session",
                "invalid-platform", "missing-occurred-at"),
                result.rejected().stream().map(r -> r.reason()).toList());
    }

    @Test
    @DisplayName("The free text of the exit survey is kept apart from the event")
    void separatesFreeText() {
        var result = service.handle(batch(event("e1", "simulation_exit_reason", key,
                Map.of("reason", "too-long", "stepIndex", 2, "freeText", "Me llamaron por telefono"))));

        assertEquals(1, result.accepted());
        var saved = ArgumentCaptor.forClass(UsageEvent.class);
        verify(events).save(saved.capture());
        assertFalse(saved.getValue().getProperties().contains("Me llamaron"));
        assertTrue(saved.getValue().getProperties().contains("\"hasFreeText\":true"));
        var feedback = ArgumentCaptor.forClass(ExitFeedback.class);
        verify(feedbacks).save(feedback.capture());
        assertEquals("Me llamaron por telefono", feedback.getValue().getFreeText());
        assertEquals(key, feedback.getValue().getUserKey());
        assertEquals(2, feedback.getValue().getStepIndex());
    }

    @Test
    @DisplayName("A reason outside the five options of the survey is rejected")
    void rejectsUnknownExitReason() {
        var result = service.handle(batch(event("e1", "simulation_exit_reason", key,
                Map.of("reason", "i-was-bored"))));

        assertEquals("invalid-reason", result.rejected().get(0).reason());
        verify(feedbacks, never()).save(any());
    }

    @Test
    @DisplayName("A new user is assigned once and the assignment is recorded")
    void assignsAndRecordsOnce() {
        when(assignments.findByUserKeyAndExperiment(anyString(), anyString())).thenReturn(Optional.empty());

        var first = service.handle(new AssignExperimentsCommand("ana", true));

        assertEquals(key, first.userKey());
        assertEquals(2, first.assignments().size());
        verify(assignments, org.mockito.Mockito.times(2)).save(any(ExperimentAssignment.class));
    }

    @Test
    @DisplayName("A recorded assignment is returned as it was, even if the rule would now differ")
    void returnsStoredAssignment() {
        when(assignments.findByUserKeyAndExperiment(key, "welcome-guide"))
                .thenReturn(Optional.of(new ExperimentAssignment(1L, key, "welcome-guide", "B", NOW)));
        when(assignments.findByUserKeyAndExperiment(key, "coupon-price"))
                .thenReturn(Optional.of(new ExperimentAssignment(2L, key, "coupon-price", "C", NOW)));

        var result = service.handle(new AssignExperimentsCommand("ana", true));

        assertEquals("B", result.assignments().get("welcome-guide"));
        assertEquals("C", result.assignments().get("coupon-price"));
        verify(assignments, never()).save(any());
    }

    @Test
    @DisplayName("An excluded user such as an administrator receives the standard experience unrecorded")
    void excludedUserGetsStandardExperience() {
        var result = service.handle(new AssignExperimentsCommand("admin", false));

        assertEquals("A", result.assignments().get("welcome-guide"));
        assertEquals("B", result.assignments().get("coupon-price"));
        verify(assignments, never()).save(any());
    }

    @Test
    @DisplayName("A closed experiment gives the standard variant and records nothing")
    void closedExperimentGivesStandard() {
        var closedService = new ExperimentationCommandServiceImpl(events, feedbacks, assignments,
                new ExperimentCatalog(true, false), userKeys, JsonMapper.builder().build());
        when(assignments.findByUserKeyAndExperiment(anyString(), anyString())).thenReturn(Optional.empty());

        var result = closedService.handle(new AssignExperimentsCommand("ana", true));

        assertEquals("B", result.assignments().get("coupon-price"));
        assertFalse(result.active().get("coupon-price"));
        verify(assignments, org.mockito.Mockito.times(1)).save(any(ExperimentAssignment.class));
    }
}
