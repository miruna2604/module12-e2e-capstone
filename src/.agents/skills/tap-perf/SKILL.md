---
name: tap-perf
description: Measure scoped local RWA API or UI performance and report samples, percentiles, and limitations.
---

# Performance smoke checks

Use only for a requested performance check. Confirm the target is local and healthy, define sample size and concurrency before measurement, and keep request volume modest. Capture environment and code revision where relevant. Report raw sample count, units, p50/p95/max, errors, and comparison baseline if one exists.

Treat laptop and JSON-database measurements as smoke evidence, not production capacity. Avoid load testing, production hosts, or new dependencies without explicit authorization. Do not run ordinary test suites as a substitute. Consult `../RWA/.claude/skills/tap-perf/SKILL.md` for source budgets and reporting expectations, but verify applicability to this Java project.
