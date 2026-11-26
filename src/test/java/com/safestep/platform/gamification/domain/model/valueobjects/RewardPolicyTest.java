package com.safestep.platform.gamification.domain.model.valueobjects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RewardPolicyTest {

    @Test
    @DisplayName("calculate should pay the full coins and XP for a perfect first attempt (AAA)")
    void calculate_PerfectFirstAttempt_PaysFullReward() {
        // Act
        var reward = RewardPolicy.calculate(101, 420, 1.0, 0);

        // Assert
        assertTrue(reward.successful());
        assertEquals(1.0, reward.multiplier());
        assertEquals(101, reward.coins());
        assertEquals(420, reward.xp());
    }

    @ParameterizedTest(name = "{0} earlier successes pay {1} coins")
    @CsvSource({"0,101", "1,50", "2,25", "3,12", "4,6"})
    @DisplayName("calculate should halve the coins for each earlier successful attempt (AAA)")
    void calculate_EarlierSuccesses_HalveTheCoins(long earlier, int expectedCoins) {
        // Act
        var reward = RewardPolicy.calculate(101, 420, 1.0, earlier);

        // Assert
        assertEquals(expectedCoins, reward.coins());
    }

    @Test
    @DisplayName("calculate should scale coins and XP by the accuracy (AAA)")
    void calculate_PartialAccuracy_ScalesTheReward() {
        // Act
        var reward = RewardPolicy.calculate(101, 420, 0.8, 0);

        // Assert
        assertEquals(80, reward.coins());
        assertEquals(336, reward.xp());
    }

    @Test
    @DisplayName("calculate should pay no coins below the threshold but keep proportional XP (AAA)")
    void calculate_BelowThreshold_PaysNoCoins() {
        // Act
        var reward = RewardPolicy.calculate(101, 420, 0.6, 0);

        // Assert
        assertFalse(reward.successful());
        assertEquals(0.0, reward.multiplier());
        assertEquals(0, reward.coins());
        assertEquals(252, reward.xp());
    }

    @Test
    @DisplayName("isSuccessful should accept exactly the pass threshold (AAA)")
    void isSuccessful_ExactlyAtThreshold_IsSuccessful() {
        assertTrue(RewardPolicy.isSuccessful(0.7));
        assertFalse(RewardPolicy.isSuccessful(0.69));
    }
}
