#!/usr/bin/env python3
"""Generates MOCK usage events for the experiments of chapter 8 of the SafeStep report.

The professor of the course allowed the teams to mock the data of the experiments. This script does it in
a reproducible way: with a fixed seed it produces an event log with the same columns as the ``usage_events``
table of the backend (``eventId, name, userKey, sessionId, platform, appVersion, occurredAt, properties,
assignments``), so ``analyze_experiments.py`` can read it exactly as it would read a database export.

IMPORTANT: these are simulated people, not real users. The "true" effects below are assumptions chosen
before running the script (they are not tuned to obtain a result); the analysis then recovers them, with
sampling noise, as a real experiment would. The output is evidence that the analysis procedure works, not
evidence about the behaviour of real SafeStep users.

Only the Python standard library is used.  Usage:  python simulate_events.py [output.csv]
"""
import csv
import hashlib
import json
import random
import struct
import sys
from datetime import datetime, timedelta, timezone

SEED = 20261126
SALT = "safestep-experiments-salt"            # same default as the backend (safestep.experiments.user-key-salt)
START = datetime(2026, 11, 30, 9, 0, tzinfo=timezone.utc)   # day 0 of the simulated pilot

# --- Assumed true behaviour (declared before running; see section 8.4 of the report) -----------------------
PLANNED = {"welcome-guide": 91, "coupon-price": 115}        # sample per variant planned in 8.2.5
ACTIVATION = {"A": 0.50, "B": 0.66}                           # Q1: first simulation finished in 7 days
START_RATE = 0.80                                             # share of new users that start a simulation
REDEEM = {"A": 0.58, "B": 0.42, "C": 0.30}                    # Q7: first coupon redeemed in 30 days
PRICE = {"A": 100, "B": 150, "C": 200}
RETENTION = {"welcome-guide": {"A": 0.45, "B": 0.45},         # health metric M4 (return between day 2 and 7)
             "coupon-price": {"A": 0.45, "B": 0.45, "C": 0.43}}
GUIDE_COMPLETED = 0.62                                        # share of the guide variant that reads the 3 steps
EXIT_PROMPT = 0.90                                            # abandon after answering >= 1 step -> prompt shown
EXIT_RESPONSE = 0.55                                          # share that answers the prompt
EXIT_REASONS = {"too-long": 0.32, "too-hard": 0.18, "coins-unclear": 0.22, "interrupted": 0.18, "other": 0.10}
EXIT_STEP = {1: 0.25, 2: 0.35, 3: 0.25, 4: 0.15}
FREE_TEXT_SHARE = 0.25
SIMULATIONS = [("rcp-basico", "RCP", "Basico"), ("atragantamiento", "Atragantamiento", "Basico"),
               ("quemaduras", "Quemaduras", "Intermedio"), ("hemorragia", "Hemorragia", "Intermedio")]
COLUMNS = ["eventId", "name", "userKey", "sessionId", "platform", "appVersion", "occurredAt",
           "properties", "assignments"]


def sha256(text):
    return hashlib.sha256(text.encode("utf-8")).digest()


def user_key(username):
    return sha256(f"{SALT}:{username}").hex()[:16]


def variant_of(experiment, variants, key):
    """Same rule as VariantAssigner.java: first 4 bytes of SHA-256(experiment:userKey) modulo variants."""
    bucket = struct.unpack(">I", sha256(f"{experiment}:{key}")[:4])[0]
    return variants[bucket % len(variants)]


class Log:
    def __init__(self, rng):
        self.rng = rng
        self.rows = []
        self.counter = 0

    def add(self, name, key, session, when, props, assignments):
        self.counter += 1
        event_id = f"mock-{self.counter:07d}"
        self.rows.append({"eventId": event_id, "name": name, "userKey": key, "sessionId": session,
                          "platform": "web", "appVersion": "1.0.0",
                          "occurredAt": when.strftime("%Y-%m-%dT%H:%M:%SZ"),
                          "properties": json.dumps(props, separators=(",", ":")),
                          "assignments": json.dumps(assignments, separators=(",", ":"))})


def recruit(experiment, variants, prefix, rng):
    """Creates users until every variant has its planned sample; extra users of a full variant are not enrolled."""
    users, counts, index = [], {v: 0 for v in variants}, 0
    while min(counts.values()) < PLANNED[experiment]:
        index += 1
        username = f"{prefix}-{index:04d}"
        key = user_key(username)
        variant = variant_of(experiment, variants, key)
        if counts[variant] < PLANNED[experiment]:
            counts[variant] += 1
            users.append((username, key, variant))
    rng.shuffle(users)
    return users


def simulate_guide_cohort(log, rng, users, first_day):
    for number, (username, key, variant) in enumerate(users):
        day = first_day + rng.randrange(0, 56)                        # registered during the 8 weeks of phase 1
        registered = START + timedelta(days=day, hours=rng.randrange(0, 12), minutes=rng.randrange(60))
        session = f"ses-{key[:6]}-1"
        assignments = {"welcome-guide": variant}
        log.add("account_registered", key, session, registered, {}, assignments)
        log.add("session_started", key, session, registered + timedelta(minutes=1), {"balance": 0}, assignments)
        moment = registered + timedelta(minutes=2)
        if variant == "B":
            log.add("welcome_guide_viewed", key, session, moment, {}, assignments)
            reads_all = rng.random() < GUIDE_COMPLETED
            steps = 3 if reads_all else rng.choice([1, 2])
            for step in range(2, steps + 1):
                moment += timedelta(seconds=rng.randrange(8, 40))
                log.add("welcome_guide_step", key, session, moment, {"step": step}, assignments)
            log.add("welcome_guide_dismissed", key, session, moment + timedelta(seconds=5),
                    {"completed": reads_all}, assignments)
        if rng.random() < RETENTION["welcome-guide"][variant]:
            back = registered + timedelta(days=rng.randrange(2, 8), hours=rng.randrange(0, 10))
            log.add("session_started", key, f"ses-{key[:6]}-2", back, {"balance": rng.choice([0, 0, 105, 120])}, assignments)
        simulate_first_simulation(log, rng, key, session, variant, registered, assignments, ACTIVATION[variant])


def simulate_first_simulation(log, rng, key, session, variant, registered, assignments, activation):
    if rng.random() >= START_RATE:
        return                                                            # never started a simulation
    sim_id, emergency, difficulty = rng.choice(SIMULATIONS)
    start = registered + timedelta(hours=rng.randrange(1, 60), minutes=rng.randrange(60))
    log.add("simulation_started", key, session, start,
            {"simulationId": sim_id, "emergencyType": emergency, "difficulty": difficulty, "entryPoint": "catalog"},
            assignments)
    completes = rng.random() < activation / START_RATE
    steps_done = 4 if completes else rng.choices(list(EXIT_STEP), weights=list(EXIT_STEP.values()))[0]
    moment = start
    for step in range(1, steps_done + 1):
        moment += timedelta(seconds=rng.randrange(20, 90))
        log.add("simulation_step_answered", key, session, moment, {"stepIndex": step, "correct": rng.random() < 0.8},
                assignments)
    if completes:
        accuracy = rng.choice([75, 80, 90, 100])
        passed = accuracy >= 70
        coins = int(rng.randrange(101, 180) * accuracy / 100) if passed else 0
        log.add("simulation_completed", key, session, moment + timedelta(seconds=30),
                {"simulationId": sim_id, "accuracy": accuracy, "passed": passed, "attemptNumber": 1,
                 "earnedCoins": coins, "multiplier": 1, "passThreshold": 70}, assignments)
    elif rng.random() < EXIT_PROMPT:
        log.add("simulation_exit_prompted", key, session, moment + timedelta(seconds=10), {"stepIndex": steps_done},
                assignments)
        if rng.random() < EXIT_RESPONSE:
            reason = rng.choices(list(EXIT_REASONS), weights=list(EXIT_REASONS.values()))[0]
            has_text = rng.random() < FREE_TEXT_SHARE
            log.add("simulation_exit_reason", key, session, moment + timedelta(seconds=25),
                    {"reason": reason, "hasFreeText": has_text, "stepIndex": steps_done}, assignments)


def simulate_price_cohort(log, rng, users, first_day):
    for username, key, variant in users:
        day = first_day + rng.randrange(0, 56)
        registered = START + timedelta(days=day, hours=rng.randrange(0, 12), minutes=rng.randrange(60))
        session = f"ses-{key[:6]}-1"
        assignments = {"coupon-price": variant}
        log.add("account_registered", key, session, registered, {}, assignments)
        log.add("session_started", key, session, registered + timedelta(minutes=1), {"balance": 0}, assignments)
        # Population of Q7: users who earned at least 100 SafeCoins (they finished and passed a simulation).
        sim_id, emergency, difficulty = rng.choice(SIMULATIONS)
        start = registered + timedelta(hours=rng.randrange(1, 30))
        log.add("simulation_started", key, session, start,
                {"simulationId": sim_id, "emergencyType": emergency, "difficulty": difficulty, "entryPoint": "catalog"},
                assignments)
        earned = rng.randrange(105, 180)
        log.add("simulation_completed", key, session, start + timedelta(minutes=5),
                {"simulationId": sim_id, "accuracy": 100, "passed": True, "attemptNumber": 1, "earnedCoins": earned,
                 "multiplier": 1, "passThreshold": 70}, assignments)
        viewed = start + timedelta(minutes=9)
        log.add("coupon_viewed", key, session, viewed, {"balance": earned}, assignments)
        if rng.random() < RETENTION["coupon-price"][variant]:
            back = registered + timedelta(days=rng.randrange(2, 8), hours=rng.randrange(0, 10))
            log.add("session_started", key, f"ses-{key[:6]}-2", back, {"balance": earned}, assignments)
        if rng.random() < REDEEM[variant]:
            when = viewed + timedelta(days=rng.randrange(0, 30), hours=rng.randrange(0, 20))
            balance_before = max(earned, PRICE[variant]) + rng.randrange(0, 60)   # kept practising until it could pay
            log.add("coupon_redeemed", key, f"ses-{key[:6]}-3", when,
                    {"couponId": "cpn-5", "costShown": PRICE[variant], "balanceBefore": balance_before}, assignments)


def main():
    out = sys.argv[1] if len(sys.argv) > 1 else "eventos-simulados.csv"
    rng = random.Random(SEED)
    log = Log(rng)
    guide_users = recruit("welcome-guide", ["A", "B"], "mock-guide", rng)
    price_users = recruit("coupon-price", ["A", "B", "C"], "mock-price", rng)
    simulate_guide_cohort(log, rng, guide_users, first_day=0)            # phase 1: weeks 1-8 (Q1 and Q5)
    simulate_price_cohort(log, rng, price_users, first_day=70)           # phase 2: later, after Q1 is closed (Q7)
    log.rows.sort(key=lambda row: (row["occurredAt"], row["eventId"]))
    with open(out, "w", newline="", encoding="utf-8") as handle:
        writer = csv.DictWriter(handle, fieldnames=COLUMNS)
        writer.writeheader()
        writer.writerows(log.rows)
    print(f"{len(log.rows)} mock events for {len(guide_users)} + {len(price_users)} simulated users -> {out}")


if __name__ == "__main__":
    main()
