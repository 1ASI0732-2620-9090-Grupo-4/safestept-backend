#!/usr/bin/env python3
"""Analyses the usage-event log of the SafeStep experiments (chapter 8, section 8.4).

Input : a CSV with the columns of the ``usage_events`` table (a database export or the mock log made by
        ``simulate_events.py``).
Output: ``resultados.json`` with every number used in the report, ``resultados.md`` with the tables, and the
        figures (PNG) of the three experiments.

What is computed follows sections 8.2.2 (metrics), 8.2.5 (alpha, Bonferroni, decision rules) and 8.2.3 (health
metrics) of the report:
  Q1  M1 activation (first simulation finished within 7 days of registering), two-proportion z-test, alpha 0.05;
      M13 time to the first simulation, M14 guide skip rate, M4 retention as a health metric.
  Q7  M6 first coupon redeemed within 30 days, each price against the 150-coin control, Bonferroni alpha 0.025;
      M5 coin economy and M4 retention as health metrics.
  Q5  M10 exit reasons, M11 response rate, M12 step of abandonment (exploratory: no hypothesis test).

Only the Python standard library and Pillow (for the figures, optional) are used.
Usage:  python analyze_experiments.py eventos-simulados.csv [output-directory]
"""
import csv
import json
import math
import os
import sys
from collections import Counter, defaultdict
from datetime import datetime, timedelta

Z_95 = 1.959964          # Z(1 - 0.05/2)
Z_975 = 2.241403         # Z(1 - 0.025/2): Bonferroni, two comparisons against the same control
ALPHA = {"welcome-guide": 0.05, "coupon-price": 0.025}
MDE_POINTS = {"welcome-guide": 20.0, "coupon-price": 20.0}
HEALTH_MARGIN_POINTS = 5.0
PRICE = {"A": 100, "B": 150, "C": 200}


# ----------------------------------------------------------------------------------------------- statistics
def norm_cdf(x):
    return 0.5 * (1.0 + math.erf(x / math.sqrt(2.0)))


def two_proportion_test(k1, n1, k2, n2):
    """Pooled z-test for p1 - p2 (two-sided). Returns (difference, z, p-value)."""
    p1, p2 = k1 / n1, k2 / n2
    pooled = (k1 + k2) / (n1 + n2)
    se = math.sqrt(pooled * (1 - pooled) * (1 / n1 + 1 / n2))
    z = (p1 - p2) / se if se > 0 else 0.0
    return p1 - p2, z, 2 * (1 - norm_cdf(abs(z)))


def difference_interval(k1, n1, k2, n2, z):
    """Wald interval for p1 - p2 with the given critical value."""
    p1, p2 = k1 / n1, k2 / n2
    se = math.sqrt(p1 * (1 - p1) / n1 + p2 * (1 - p2) / n2)
    return (p1 - p2) - z * se, (p1 - p2) + z * se


def wilson_interval(k, n, z=Z_95):
    """Wilson score interval for one proportion."""
    if n == 0:
        return 0.0, 0.0
    p = k / n
    denominator = 1 + z * z / n
    center = (p + z * z / (2 * n)) / denominator
    half = z * math.sqrt(p * (1 - p) / n + z * z / (4 * n * n)) / denominator
    return center - half, center + half


def pct(x):
    return round(100 * x, 1)


# ------------------------------------------------------------------------------------------------- reading
def read_events(path):
    events = defaultdict(list)                     # userKey -> [events], oldest first
    with open(path, newline="", encoding="utf-8") as handle:
        for row in csv.DictReader(handle):
            row["properties"] = json.loads(row["properties"] or "{}")
            row["assignments"] = json.loads(row["assignments"] or "{}")
            row["when"] = datetime.strptime(row["occurredAt"], "%Y-%m-%dT%H:%M:%SZ")
            events[row["userKey"]].append(row)
    for items in events.values():
        items.sort(key=lambda e: e["when"])
    return events


def users_of(events, experiment):
    """Users that registered while the experiment was running, with their variant and registration time."""
    users = {}
    for key, items in events.items():
        registered = next((e for e in items if e["name"] == "account_registered"), None)
        if registered and experiment in registered["assignments"]:
            users[key] = (registered["assignments"][experiment], registered["when"])
    return users


def first(items, name, after=None, within=None):
    for event in items:
        if event["name"] != name:
            continue
        if after is not None and event["when"] < after:
            continue
        if within is not None and event["when"] > after + within:
            continue
        return event
    return None


def retained(items, registered):
    """M4: the user comes back between day 2 and day 7 after registering."""
    return any(e["name"] == "session_started" and registered + timedelta(days=2) <= e["when"] <= registered + timedelta(days=7)
               for e in items)


# ---------------------------------------------------------------------------------------------- experiments
def compare(label, group, control, alpha, z_interval, mde):
    k1, n1, k2, n2 = group[0], group[1], control[0], control[1]
    diff, z, p = two_proportion_test(k1, n1, k2, n2)
    low, high = difference_interval(k1, n1, k2, n2, z_interval)
    return {"comparison": label, "n": n1, "successes": k1, "rate": pct(k1 / n1),
            "control_n": n2, "control_successes": k2, "control_rate": pct(k2 / n2),
            "difference_points": pct(diff), "z": round(z, 3), "p_value": round(p, 4),
            "ci_low_points": pct(low), "ci_high_points": pct(high), "alpha": alpha,
            "significant": p < alpha, "reaches_mde": abs(100 * diff) >= mde}


def decision(result, health_ok, sample_complete, favourable):
    """Decision rules of section 8.2.5, checked in this order."""
    if not sample_complete:
        return "Informar como evidencia preliminar"
    if not result["significant"]:
        return "Descartar (se mantiene H0)"
    if not favourable:
        return "Descartar (el efecto va en sentido contrario al esperado)"
    if not health_ok:
        return "No adoptar (métrica de salud deteriorada)"
    return "Adoptar" if result["reaches_mde"] else "Iterar (efecto menor que el MDE)"


def analyse_guide(events):
    users = users_of(events, "welcome-guide")
    groups = {"A": [0, 0], "B": [0, 0]}
    retention = {"A": [0, 0], "B": [0, 0]}
    hours = {"A": [], "B": []}
    for key, (variant, registered) in users.items():
        items = events[key]
        groups[variant][1] += 1
        done = first(items, "simulation_completed", after=registered, within=timedelta(days=7))
        if done:
            groups[variant][0] += 1
            hours[variant].append((done["when"] - registered).total_seconds() / 3600)
        retention[variant][1] += 1
        retention[variant][0] += retained(items, registered)
    shown = skipped = 0
    for items in events.values():
        for event in items:
            if event["name"] == "welcome_guide_viewed":
                shown += 1
            if event["name"] == "welcome_guide_dismissed" and not event["properties"].get("completed"):
                skipped += 1
    main = compare("M1 activación: B (con guía) frente a A (control)", groups["B"], groups["A"], ALPHA["welcome-guide"], Z_95,
                   MDE_POINTS["welcome-guide"])
    health = compare("M4 retención día 2-7: B frente a A", retention["B"], retention["A"], ALPHA["welcome-guide"], Z_95, 0)
    health_ok = health["difference_points"] >= -HEALTH_MARGIN_POINTS
    median = lambda values: round(sorted(values)[len(values) // 2], 1) if values else None
    return {"main": main, "health": health, "health_ok": health_ok,
            "decision": decision(main, health_ok, min(g[1] for g in groups.values()) >= 91, main["difference_points"] > 0),
            "m13_median_hours": {v: median(hours[v]) for v in hours},
            "m14_skip_rate": {"viewed": shown, "skipped": skipped, "rate": pct(skipped / shown) if shown else None},
            "groups": {v: {"n": g[1], "activated": g[0], "rate": pct(g[0] / g[1]),
                           "wilson": [pct(x) for x in wilson_interval(g[0], g[1])]} for v, g in groups.items()}}


def analyse_price(events):
    users = users_of(events, "coupon-price")
    groups = {v: [0, 0] for v in PRICE}
    retention = {v: [0, 0] for v in PRICE}
    earned = Counter()
    spent = Counter()
    for key, (variant, registered) in users.items():
        items = events[key]
        viewed = first(items, "coupon_viewed", after=registered)
        if not viewed or viewed["properties"].get("balance", 0) < 100:
            continue                                                  # population of Q7: earned at least 100 SafeCoins
        groups[variant][1] += 1
        redeemed = first(items, "coupon_redeemed", after=viewed["when"], within=timedelta(days=30))
        if redeemed:
            groups[variant][0] += 1
            spent[variant] += redeemed["properties"]["costShown"]
        retention[variant][1] += 1
        retention[variant][0] += retained(items, registered)
        earned[variant] += sum(e["properties"].get("earnedCoins", 0) for e in items if e["name"] == "simulation_completed")
    results = {}
    for variant in ("A", "C"):
        main = compare(f"M6 canje a 30 días: {PRICE[variant]} monedas ({variant}) frente a 150 ({'B'})",
                       groups[variant], groups["B"], ALPHA["coupon-price"], Z_975, MDE_POINTS["coupon-price"])
        health = compare(f"M4 retención día 2-7: {variant} frente a B", retention[variant], retention["B"],
                         ALPHA["coupon-price"], Z_975, 0)
        health_ok = health["difference_points"] >= -HEALTH_MARGIN_POINTS
        expected_direction = main["difference_points"] > 0 if variant == "A" else main["difference_points"] < 0
        verdict = decision(main, health_ok, min(g[1] for g in groups.values()) >= 115, expected_direction)
        if variant == "C" and main["significant"] and expected_direction:
            # The 200-coin variant is not a candidate to adopt: H1 only expects it to lower the redemption rate.
            verdict = "Confirma el sentido de H1 (a mayor precio, menos canje); no es candidata a adoptarse"
        results[variant] = {"main": main, "health": health, "health_ok": health_ok, "decision": verdict}
    economy = {v: round(earned[v] / spent[v], 2) if spent[v] else None for v in PRICE}
    return {"comparisons": results, "m5_earned_over_spent": economy,
            "groups": {v: {"n": g[1], "redeemed": g[0], "rate": pct(g[0] / g[1]),
                           "wilson": [pct(x) for x in wilson_interval(g[0], g[1])]} for v, g in groups.items()}}


def analyse_exit(events):
    prompted = Counter()
    reasons = Counter()
    text = 0
    for items in events.values():
        for event in items:
            if event["name"] == "simulation_exit_prompted":
                prompted[event["properties"]["stepIndex"]] += 1
            if event["name"] == "simulation_exit_reason":
                reasons[event["properties"]["reason"]] += 1
                text += bool(event["properties"].get("hasFreeText"))
    total_prompted, total_reasons = sum(prompted.values()), sum(reasons.values())
    table = []
    for reason, count in reasons.most_common():
        low, high = wilson_interval(count, total_reasons)
        table.append({"reason": reason, "count": count, "percent": pct(count / total_reasons),
                      "ci_low": pct(low), "ci_high": pct(high), "act": count / total_reasons > 0.30})
    return {"prompted": total_prompted, "responses": total_reasons, "m11_response_rate": pct(total_reasons / total_prompted),
            "m10": table, "m12_step": {str(k): {"count": v, "percent": pct(v / total_prompted)} for k, v in sorted(prompted.items())},
            "with_free_text": text, "sufficient": total_reasons >= 30}


# ----------------------------------------------------------------------------------------------- outputs
def markdown(results):
    guide, price, exit_ = results["Q1"], results["Q7"], results["Q5"]
    lines = ["# Resultados del análisis (datos simulados)", "",
             f"Eventos analizados: {results['events']}. Usuarios simulados: {results['users']}.", "",
             "## Q1 - Guía de bienvenida", "",
             "| Variante | Usuarios | Activados (M1) | Tasa | IC 95 % (Wilson) |", "| --- | ---: | ---: | ---: | --- |"]
    for variant, data in guide["groups"].items():
        label = "A (control)" if variant == "A" else "B (con guía)"
        lines.append(f"| {label} | {data['n']} | {data['activated']} | {data['rate']} % | {data['wilson'][0]} % - {data['wilson'][1]} % |")
    m = guide["main"]
    lines += ["", f"Diferencia {m['difference_points']} puntos (IC 95 %: {m['ci_low_points']} a {m['ci_high_points']}), "
              f"z = {m['z']}, p = {m['p_value']}. Decisión: **{guide['decision']}**.", "",
              "## Q7 - Precio del primer cupón", "",
              "| Variante | Precio | Elegibles | Canjearon (M6) | Tasa | IC 95 % (Wilson) |", "| --- | ---: | ---: | ---: | ---: | --- |"]
    for variant, data in price["groups"].items():
        lines.append(f"| {variant} | {PRICE[variant]} | {data['n']} | {data['redeemed']} | {data['rate']} % | "
                     f"{data['wilson'][0]} % - {data['wilson'][1]} % |")
    for variant, data in price["comparisons"].items():
        m = data["main"]
        lines.append(f"\n{m['comparison']}: diferencia {m['difference_points']} puntos (IC 97.5 %: {m['ci_low_points']} a "
                     f"{m['ci_high_points']}), z = {m['z']}, p = {m['p_value']} (alfa {m['alpha']}). Decisión: **{data['decision']}**.")
    lines += ["", "## Q5 - Motivos de abandono", "", f"Mensajes mostrados: {exit_['prompted']}; respuestas: {exit_['responses']} "
              f"(M11 = {exit_['m11_response_rate']} %).", "", "| Motivo | Respuestas | % | IC 95 % |", "| --- | ---: | ---: | --- |"]
    for row in exit_["m10"]:
        lines.append(f"| {row['reason']} | {row['count']} | {row['percent']} % | {row['ci_low']} % - {row['ci_high']} % |")
    return "\n".join(lines) + "\n"


def figures(results, directory):
    try:
        from PIL import Image, ImageDraw, ImageFont
    except ImportError:
        print("Pillow is not installed: figures skipped")
        return
    def load_font(size):
        # The built-in bitmap font has no accented letters; use a system TrueType font when there is one.
        for candidate in ("arial.ttf", "DejaVuSans.ttf", "Arial.ttf", "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"):
            try:
                return ImageFont.truetype(candidate, size)
            except OSError:
                continue
        return ImageFont.load_default()

    font, small = load_font(16), load_font(13)

    def bars(name, title, data, unit, colours, xmax):
        width, height, left, top = 900, 130 + 62 * len(data), 230, 70
        image = Image.new("RGB", (width, height), "white")
        draw = ImageDraw.Draw(image)
        draw.text((20, 18), title, fill="#111827", font=font)
        for tick in range(0, int(xmax) + 1, 10):
            x = left + (width - left - 60) * tick / xmax
            draw.line([(x, top - 8), (x, height - 40)], fill="#e5e7eb")
            draw.text((x - 8, height - 32), f"{tick}", fill="#6b7280", font=small)
        draw.text((left, height - 16), unit, fill="#6b7280", font=small)
        for index, (label, value, low, high) in enumerate(data):
            y = top + 62 * index
            scale = (width - left - 60) / xmax
            draw.text((20, y + 8), label, fill="#111827", font=font)
            draw.rectangle([left, y, left + value * scale, y + 30], fill=colours[index % len(colours)])
            draw.line([(left + low * scale, y + 15), (left + high * scale, y + 15)], fill="#111827", width=2)
            draw.line([(left + low * scale, y + 8), (left + low * scale, y + 22)], fill="#111827", width=2)
            draw.line([(left + high * scale, y + 8), (left + high * scale, y + 22)], fill="#111827", width=2)
            draw.text((left + high * scale + 8, y + 7), f"{value} %", fill="#111827", font=small)
        image.save(os.path.join(directory, name))

    g = results["Q1"]["groups"]
    bars("q1-activacion.png", "Q1 (datos simulados): primera simulación terminada en 7 días, con IC 95 %",
         [(f"A control (n={g['A']['n']})", g["A"]["rate"], *g["A"]["wilson"]),
          (f"B con guía (n={g['B']['n']})", g["B"]["rate"], *g["B"]["wilson"])], "% de usuarios", ["#9ca3af", "#0ea5e9"], 100)
    p = results["Q7"]["groups"]
    bars("q7-canje.png", "Q7 (datos simulados): primer cupón canjeado en 30 días, con IC 95 %",
         [(f"{PRICE[v]} monedas (n={p[v]['n']})", p[v]["rate"], *p[v]["wilson"]) for v in ("A", "B", "C")],
         "% de elegibles", ["#22c55e", "#9ca3af", "#f97316"], 100)
    e = results["Q5"]["m10"]
    names = {"too-long": "Es muy larga", "too-hard": "Es muy difícil", "coins-unclear": "No entendí las monedas",
             "interrupted": "Me interrumpieron", "other": "Otro motivo"}
    bars("q5-motivos.png", f"Q5 (datos simulados): motivos de abandono ({results['Q5']['responses']} respuestas), con IC 95 %",
         [(names[r["reason"]], r["percent"], r["ci_low"], r["ci_high"]) for r in e], "% de respuestas",
         ["#0ea5e9"], 60)


def main():
    path = sys.argv[1] if len(sys.argv) > 1 else "eventos-simulados.csv"
    directory = sys.argv[2] if len(sys.argv) > 2 else "."
    os.makedirs(directory, exist_ok=True)
    events = read_events(path)
    results = {"source": os.path.basename(path), "events": sum(len(v) for v in events.values()), "users": len(events),
               "Q1": analyse_guide(events), "Q7": analyse_price(events), "Q5": analyse_exit(events)}
    with open(os.path.join(directory, "resultados.json"), "w", encoding="utf-8") as handle:
        json.dump(results, handle, indent=2, ensure_ascii=False)
    with open(os.path.join(directory, "resultados.md"), "w", encoding="utf-8") as handle:
        handle.write(markdown(results))
    figures(results, directory)
    print(markdown(results))


if __name__ == "__main__":
    main()
