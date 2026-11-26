@experiments @TS32 @TS33 @US65
Feature: Usage events and experiment variants
  As the SafeStep team
  I want the platform to record usage events and give each user a stable variant
  So that the experiments of chapter 8 collect trustworthy data

  Scenario: A player always receives the same variant
    Given a signed-in player
    When the player asks for their experiment variants twice
    Then both answers are identical
    And the welcome guide variant is "A" or "B"

  Scenario: A player sends a batch of valid usage events
    Given a signed-in player
    When the player sends the events "welcome_guide_viewed" and "coupon_viewed"
    Then the response status is 200
    And 2 events were accepted and 0 were rejected

  Scenario: The same event sent twice is stored once
    Given a signed-in player
    When the player sends the event "coupon_viewed" twice with the same identifier
    Then 0 events were accepted and 0 were rejected
    And the second batch reports 1 duplicates

  Scenario: An event with an unknown name is rejected without affecting the rest
    Given a signed-in player
    When the player sends the events "coupon_viewed" and "page_scrolled"
    Then 1 events were accepted and 1 were rejected
    And the rejected event reason is "unknown-event"

  Scenario: A player cannot send events for another user
    Given a signed-in player
    When the player sends an event with the key of another user
    Then 0 events were accepted and 1 were rejected
    And the rejected event reason is "user-key-mismatch"

  Scenario: An anonymous visitor cannot send events
    When an anonymous visitor sends a usage event
    Then the response status is 401

  Scenario: An administrator sees how many users each variant has
    Given an administrator is signed in
    When the administrator opens the experiment progress
    Then the response status is 200
    And the progress lists the experiment "welcome-guide" without any outcome

  Scenario: A regular player cannot open the experiment progress
    Given a signed-in player
    When the player opens the experiment progress
    Then the response status is 403
