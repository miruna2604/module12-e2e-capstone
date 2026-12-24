---
name: tap-e2e
description: Design and implement approved end-to-end RWA journeys using the existing Java Playwright API and UI layers.
---

# End-to-end journeys

Inspect actual Java API clients, `framework.api.ApiClients`, `framework.ui` page objects, the scenarios under `test/features/` (especially `hybrid/` and `database/`) and their steps. Keep a journey focused on a user outcome across relevant layers; use API setup for unrelated preconditions and UI actions for behavior under test. Specify data ownership, expected side effects, cleanup, and failure artifacts.

Before implementation, present the full flow and files and wait for approval. Do not assume TypeScript fixtures, projects, tags, or test paths exist here. Avoid order dependence and shared mutable state. Do not run the journey unless requested. Consult `../RWA/.claude/skills/tap-e2e/SKILL.md` for journey-design principles.
