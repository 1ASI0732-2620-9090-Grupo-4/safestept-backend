# Experiment data tools (chapter 8)

Two standard-library Python scripts that support section 8.4 of the report.

| Script | What it does |
| --- | --- |
| `simulate_events.py` | Generates a **mock** event log with the columns of the `usage_events` table, with a fixed seed. The professor of the course allowed teams to mock the data of the experiments; the log contains simulated people, never real users. The assumed true effects are declared at the top of the script. |
| `analyze_experiments.py` | Reads a CSV with the `usage_events` columns (the mock log, or an export of the real table) and computes the metrics of section 8.2.2, the two-proportion z-tests, the confidence intervals, the health metrics and the decision of section 8.2.5. It writes `resultados.json`, `resultados.md` and three figures. |

```powershell
python simulate_events.py datos-simulados/eventos-simulados.csv
python analyze_experiments.py datos-simulados/eventos-simulados.csv datos-simulados
```

To analyse real data, export the table (`\copy usage_events (event_id, name, user_key, session_id, platform, app_version, occurred_at, properties, assignments) to 'events.csv' csv header`),
rename the columns to `eventId, name, userKey, sessionId, platform, appVersion, occurredAt, properties, assignments`
and pass the file to `analyze_experiments.py`. The figures need Pillow (`pip install pillow`); everything else runs without installing anything.
