---
name: tap-sync-tests
description: Analyze application changes and map them to impacted Java API and UI tests and coverage gaps.
---

# Sync tests with changes

Inspect the requested git diff and relevant entries in `../RWA/tap26/memory/changes.md`. Trace changed API routes, payloads, response fields, database effects, UI selectors, and user-visible behavior to Java clients, models, page objects, tests, and API catalog entries. Cite real file and method evidence.

Return impacted tests, gaps, and an ordered update proposal. Do not edit implementation/tests or run tests unless requested. For proposed API test additions follow `../AGENTS.md` approval and catalog rules. Consult `../RWA/.claude/skills/tap-sync-tests/SKILL.md`, translating Playwright TypeScript and Cypress references to the Java source that exists.
