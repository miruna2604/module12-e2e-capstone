---
name: tap-bug
description: Turn a reproducible RWA symptom into a concise bug report with expected/actual behavior and evidence.
---

# Report a bug

Use `../RWA/.claude/skills/tap-bug/SKILL.md` and existing issue/known-defect context in `../RWA/tap26/`. Verify the symptom or clearly mark it unverified. Include title, environment, preconditions, numbered reproduction steps, expected versus actual, frequency, severity/priority, and evidence paths. Trace a suspected cause only when supported by source evidence.

Do not file an unreplicated claim as a confirmed bug. Do not modify application code or tests; list a regression-test candidate for the Java API/UI suite when appropriate.
