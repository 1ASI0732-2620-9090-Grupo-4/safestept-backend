package com.safestep.acceptance.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.safestep.acceptance.support.ApiClient;
import com.safestep.acceptance.support.PlayerFactory;
import com.safestep.acceptance.support.ScenarioContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ExperimentSteps {

    private final ApiClient api;
    private final PlayerFactory players;
    private final ScenarioContext context;

    private String firstAnswer;
    private String secondAnswer;
    private String sharedEventId;

    public ExperimentSteps(ApiClient api, PlayerFactory players, ScenarioContext context) {
        this.api = api;
        this.players = players;
        this.context = context;
    }

    @Given("a signed-in player")
    public void aSignedInPlayer() {
        players.registerAndSignIn(context, "player");
    }

    @When("the player asks for their experiment variants twice")
    public void thePlayerAsksForTheirVariantsTwice() {
        firstAnswer = api.get("/api/v1/experiments/me", context.token()).body().toString();
        var second = api.get("/api/v1/experiments/me", context.token());
        secondAnswer = second.body().toString();
        context.response(second);
    }

    @Then("both answers are identical")
    public void bothAnswersAreIdentical() {
        assertThat(secondAnswer).isEqualTo(firstAnswer);
    }

    @Then("the welcome guide variant is {string} or {string}")
    public void theWelcomeGuideVariantIs(String one, String other) {
        var variant = context.response().body().get("assignments").get("welcome-guide").asText();
        assertThat(variant).isIn(one, other);
    }

    @When("the player sends the events {string} and {string}")
    public void thePlayerSendsTheEvents(String first, String second) {
        context.response(post(List.of(event(first, UUID.randomUUID().toString(), userKey()),
                event(second, UUID.randomUUID().toString(), userKey()))));
    }

    @When("the player sends the event {string} twice with the same identifier")
    public void thePlayerSendsTheEventTwice(String name) {
        sharedEventId = UUID.randomUUID().toString();
        context.response(post(List.of(event(name, sharedEventId, userKey()))));
        firstAnswer = context.response().body().toString();
        context.response(post(List.of(event(name, sharedEventId, userKey()))));
    }

    @When("the player sends an event with the key of another user")
    public void thePlayerSendsAnEventWithAnotherKey() {
        context.response(post(List.of(event("coupon_viewed", UUID.randomUUID().toString(), "0123456789abcdef"))));
    }

    @When("an anonymous visitor sends a usage event")
    public void anAnonymousVisitorSendsAnEvent() {
        var body = Map.of("events", List.of(event("coupon_viewed", UUID.randomUUID().toString(), "0123456789abcdef")));
        context.response(api.post("/api/v1/analytics/events", body, null));
    }

    @Then("{int} events were accepted and {int} were rejected")
    public void eventsWereAcceptedAndRejected(int accepted, int rejected) {
        var body = context.response().body();
        assertThat(body.get("accepted").asInt()).isEqualTo(accepted);
        assertThat(body.get("rejected").size()).isEqualTo(rejected);
    }

    @Then("the second batch reports {int} duplicates")
    public void theSecondBatchReportsDuplicates(int duplicates) {
        assertThat(context.response().body().get("duplicates").asInt()).isEqualTo(duplicates);
    }

    @Then("the rejected event reason is {string}")
    public void theRejectedEventReasonIs(String reason) {
        assertThat(context.response().body().get("rejected").get(0).get("reason").asText()).isEqualTo(reason);
    }

    @When("the administrator opens the experiment progress")
    @When("the player opens the experiment progress")
    public void openTheProgress() {
        context.response(api.get("/api/v1/experiments/progress", context.token()));
    }

    @Then("the progress lists the experiment {string} without any outcome")
    public void theProgressListsTheExperiment(String name) {
        var body = context.response().body();
        var found = false;
        for (var experiment : body) {
            if (name.equals(experiment.get("name").asText())) {
                found = true;
                assertThat(experiment.has("variants")).isTrue();
                assertThat(experiment.toString()).doesNotContain("conversion").doesNotContain("pValue");
            }
        }
        assertThat(found).as("experiment %s should be listed", name).isTrue();
    }

    private String userKey() {
        return api.get("/api/v1/experiments/me", context.token()).body().get("userKey").asText();
    }

    private Map<String, Object> event(String name, String eventId, String userKey) {
        var properties = "coupon_viewed".equals(name) ? Map.<String, Object>of("balance", 100) : Map.<String, Object>of();
        var event = new java.util.LinkedHashMap<String, Object>();
        event.put("eventId", eventId);
        event.put("name", name);
        event.put("userKey", userKey);
        event.put("sessionId", "ses-" + eventId.substring(0, 8));
        event.put("platform", "web");
        event.put("appVersion", "1.0.0");
        event.put("occurredAt", Instant.now().toString());
        event.put("properties", properties);
        event.put("assignments", Map.of());
        return event;
    }

    private com.safestep.acceptance.support.ApiResponse post(List<Map<String, Object>> events) {
        return api.post("/api/v1/analytics/events", Map.of("events", new ArrayList<>(events)), context.token());
    }
}
