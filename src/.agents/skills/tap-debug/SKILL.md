---
name: tap-debug
description: Reproduce and isolate a Java API/UI test or local RWA failure, then report root cause and evidence.
---

# Debug a failure

Start from the exact symptom, test method, stack trace, and current diff. Inspect `../RWA/tap26/memory/changes.md`, relevant lifecycle hooks, clients/page objects, and application code. Classify the cause as test, product, data, or environment. Prefer a deterministic reproduction and evidence from response status/body, trace, screenshot, or logs.

Do not weaken assertions or add arbitrary waits. Propose the smallest correct fix and regression test, naming its owner. Do not modify code or run tests unless requested. Consult `../RWA/.claude/skills/tap-debug/SKILL.md` for the source debugging sequence, replacing Node/TypeScript commands with actual Java/Maven commands.
