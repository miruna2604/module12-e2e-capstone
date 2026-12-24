---
name: tap-review
description: Perform a read-only, evidence-based review of Java application and API/UI test changes.
---

# Review a change

Review the requested diff, then read each changed file in context. Use `../RWA/.claude/skills/tap-review/SKILL.md` and the relevant project conventions. Check correctness, security, Java style, API status and response assertions, independent setup, UI locator stability, lifecycle cleanup, and catalog synchronization.

Return a verdict and severity-ranked findings with existing `file:line` references and actionable fixes. Distinguish blockers from suggestions. Stay read-only and do not run tests unless requested. Never approve a weakened assertion simply because it passes.
