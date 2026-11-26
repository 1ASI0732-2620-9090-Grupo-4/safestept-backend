#!/usr/bin/env python3
"""Checks of the statistics and of the simulation used in section 8.4 (python -m unittest test_experiments)."""
import math
import os
import tempfile
import unittest

import analyze_experiments as analysis
import simulate_events as simulation


def sample_size_proportions(p1, p2, alpha_z, power_z=0.8416):
    """Formula of section 8.2.5: n = (Z(1-a/2) + Z(1-b))^2 * [p1(1-p1) + p2(1-p2)] / (p2-p1)^2."""
    return math.ceil((alpha_z + power_z) ** 2 * (p1 * (1 - p1) + p2 * (1 - p2)) / (p2 - p1) ** 2)


class StatisticsTest(unittest.TestCase):
    def test_two_proportion_test_matches_a_hand_calculation(self):
        diff, z, p = analysis.two_proportion_test(50, 100, 40, 100)
        self.assertAlmostEqual(diff, 0.10)
        self.assertAlmostEqual(z, 1.4213, places=3)
        self.assertAlmostEqual(p, 0.1552, places=3)

    def test_wilson_interval_matches_the_reference_value(self):
        low, high = analysis.wilson_interval(5, 10)
        self.assertAlmostEqual(low, 0.2366, places=3)
        self.assertAlmostEqual(high, 0.7634, places=3)

    def test_the_sample_sizes_of_section_8_2_5_are_reproduced(self):
        self.assertEqual(sample_size_proportions(0.50, 0.70, 1.96), 91)       # Q1
        self.assertEqual(sample_size_proportions(0.40, 0.60, 2.2414), 115)     # Q7 with Bonferroni

    def test_decision_rules(self):
        significant = {"significant": True, "reaches_mde": True}
        small = {"significant": True, "reaches_mde": False}
        none = {"significant": False, "reaches_mde": False}
        self.assertEqual(analysis.decision(significant, True, True, True), "Adoptar")
        self.assertTrue(analysis.decision(small, True, True, True).startswith("Iterar"))
        self.assertTrue(analysis.decision(none, True, True, True).startswith("Descartar"))
        self.assertTrue(analysis.decision(significant, False, True, True).startswith("No adoptar"))
        self.assertTrue(analysis.decision(significant, True, False, True).startswith("Informar"))


class SimulationTest(unittest.TestCase):
    def test_the_simulation_is_reproducible_and_matches_the_backend_assignment(self):
        with tempfile.TemporaryDirectory() as directory:
            first, second = os.path.join(directory, "a.csv"), os.path.join(directory, "b.csv")
            for path in (first, second):
                import sys
                sys.argv = ["simulate_events.py", path]
                simulation.main()
            self.assertEqual(open(first, encoding="utf-8").read(), open(second, encoding="utf-8").read())
            events = analysis.read_events(first)
            self.assertEqual(sum(1 for _ in events), 527)
            groups = analysis.analyse_guide(events)["groups"]
            self.assertEqual((groups["A"]["n"], groups["B"]["n"]), (91, 91))

    def test_the_variant_rule_is_stable(self):
        key = simulation.user_key("mock-guide-0001")
        self.assertEqual(simulation.variant_of("coupon-price", ["A", "B", "C"], key),
                         simulation.variant_of("coupon-price", ["A", "B", "C"], key))


if __name__ == "__main__":
    unittest.main()
