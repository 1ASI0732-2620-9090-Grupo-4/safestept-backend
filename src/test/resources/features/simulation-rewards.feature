@gamification @simulation @US15 @US16
Feature: Earn SafeCoins and XP by completing simulations
  As a player training first aid
  I want to be rewarded when I complete a medical simulation
  So that I stay motivated and can later exchange coins for coupons

  Background:
    Given a signed-in player with no SafeCoins

  Scenario: A perfect first attempt pays the full reward
    When the player completes the simulation "rcp-basico" answering 5 of 5 steps correctly
    Then the response status is 201
    And the player's summary shows 101 SafeCoins and 420 XP

  Scenario: A passing attempt pays coins and XP in proportion to its accuracy
    When the player completes the simulation "rcp-basico" answering 4 of 5 steps correctly
    Then the player's summary shows 80 SafeCoins and 336 XP

  Scenario: An attempt below the 70 percent threshold pays XP but no coins
    When the player completes the simulation "rcp-basico" answering 3 of 5 steps correctly
    Then the player's summary shows 0 SafeCoins and 252 XP
    And the player's summary shows 1 completed simulation

  Scenario: Each successful repetition of the same simulation pays half of the previous one
    When the player completes the simulation "rcp-basico" answering 5 of 5 steps correctly
    And the player completes the simulation "rcp-basico" answering 5 of 5 steps correctly
    Then the player's summary shows 151 SafeCoins and 840 XP

  Scenario: A failed attempt does not reduce the reward of the next one
    When the player completes the simulation "rcp-basico" answering 3 of 5 steps correctly
    And the player completes the simulation "rcp-basico" answering 5 of 5 steps correctly
    Then the player's summary shows 101 SafeCoins and 672 XP

  Scenario: Completing a simulation counts it in the player's summary
    When the player completes the simulation "rcp-basico" with a score of 80
    Then the player's summary shows 1 completed simulation

  Scenario: A player cannot complete a simulation that does not exist
    When the player completes the simulation "ghost-simulation" with a score of 90
    Then the response status is 404

  Scenario Outline: An attempt with an out of range score is rejected
    When the player completes the simulation "rcp-basico" with a score of <score>
    Then the response status is 400

    Examples:
      | score |
      | -1    |
      | 101   |
