---
name: tap-new-test
description: Plan and add an approved Gherkin API, UI, or end-to-end scenario using the existing Playwright Java and Cucumber framework.
---

# Create one focused Gherkin scenario

Use when asked to add a test. Identify the layer from the behavior: HTTP contract/API, browser UI, or a user journey crossing layers. Read `../AGENTS.md`, `memory/API_TEST_CATALOG.md` for API coverage, `memory/HYBRID_TEST_CATALOG.md` for hybrid coverage, and the closest scenarios under `test/features/` and steps under `test/steps/`.

For API coverage, inspect `test/features/api`, `test/steps/api`, `framework.api.ApiClients`, the relevant `framework.api.clients`, request/response models, and validators. For UI coverage, inspect `test/features/ui`, `test/steps/ui`, `framework.ui.pages` and `framework.ui.UiSession`. Reuse existing steps, clients and page objects; do not invent methods or endpoints. Everything that is not a test lives in `src/main/java/framework`.

Before changing a test, present the behavior, setup/data, cleanup and hooks, the scenario with its Given/When/Then steps (which exist and which are new), assertions, feature file, and files. For API tests follow the endpoint-specific approval workflow in `../AGENTS.md`. Wait for explicit approval before implementation. Keep scenarios independent and deterministic, assert exact statuses before response values, and use AssertJ `SoftAssertions` for groups of API response checks. Update the API catalog when an approved API scenario changes.

Do not run tests unless requested. If behavior is unclear, report the uncertainty instead of weakening expected results. Consult `../RWA/.claude/skills/tap-new-test/SKILL.md` for the original test-design intent, adapting all TypeScript examples to Java.
