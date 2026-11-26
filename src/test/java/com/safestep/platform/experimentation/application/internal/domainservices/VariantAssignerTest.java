package com.safestep.platform.experimentation.application.internal.domainservices;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.safestep.platform.experimentation.domain.model.valueobjects.ExperimentDefinition;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies the assignment properties required by TS33: stable, balanced and independent. */
class VariantAssignerTest {

    private static final ExperimentDefinition GUIDE =
            new ExperimentDefinition("welcome-guide", true, List.of("A", "B"), "A", 91);
    private static final ExperimentDefinition PRICE =
            new ExperimentDefinition("coupon-price", true, List.of("A", "B", "C"), "B", 115);
    private static final int USERS = 30_000;

    @Test
    @DisplayName("The same user always receives the same variant")
    void sameUserSameVariant() {
        var first = VariantAssigner.variantFor("user-key-1", PRICE);
        for (int i = 0; i < 20; i++) {
            assertEquals(first, VariantAssigner.variantFor("user-key-1", PRICE));
        }
    }

    @Test
    @DisplayName("Three variants are spread close to one third each")
    void balancedAmongThreeVariants() {
        Map<String, Integer> counts = new HashMap<>();
        for (int i = 0; i < USERS; i++) {
            counts.merge(VariantAssigner.variantFor("user-" + i, PRICE), 1, Integer::sum);
        }
        for (var variant : PRICE.variants()) {
            double share = counts.get(variant) / (double) USERS;
            assertTrue(Math.abs(share - 1.0 / 3) < 0.02, variant + " got " + share);
        }
    }

    @Test
    @DisplayName("Two variants are spread close to one half each")
    void balancedAmongTwoVariants() {
        int withGuide = 0;
        for (int i = 0; i < USERS; i++) {
            if ("B".equals(VariantAssigner.variantFor("user-" + i, GUIDE))) {
                withGuide++;
            }
        }
        assertTrue(Math.abs(withGuide / (double) USERS - 0.5) < 0.02);
    }

    @Test
    @DisplayName("The assignments of two experiments are independent")
    void independentBetweenExperiments() {
        Map<String, Integer> joint = new HashMap<>();
        for (int i = 0; i < USERS; i++) {
            var key = "user-" + i;
            joint.merge(VariantAssigner.variantFor(key, GUIDE) + VariantAssigner.variantFor(key, PRICE),
                    1, Integer::sum);
        }
        assertEquals(6, joint.size());
        for (var count : joint.values()) {
            assertTrue(Math.abs(count / (double) USERS - 1.0 / 6) < 0.02);
        }
    }

    @Test
    @DisplayName("A closed experiment gives the standard experience to everyone")
    void inactiveExperimentGivesStandardVariant() {
        var closed = new ExperimentDefinition("coupon-price", false, List.of("A", "B", "C"), "B", 115);
        for (int i = 0; i < 100; i++) {
            assertEquals("B", VariantAssigner.variantFor("user-" + i, closed));
        }
    }
}
