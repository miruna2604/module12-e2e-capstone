---
name: tap-test-plan
description: Create a risk-based test plan for an RWA feature or change, mapped to the Java API and UI suites.
---

# Plan test coverage

Read relevant `../RWA/tap26/memory/` context, the change/diff, actual API and UI Java tests, clients, models, page objects, and OpenAPI/backend sources as appropriate. Do not assume the TypeScript test inventory describes the Java suite; verify source.

Produce scope and exclusions, risks scored likelihood × impact, coverage by API/UI/manual/contract/security/accessibility/performance layers, real feature file and scenario references, data and environment needs, and measurable entry/exit criteria. Assign proposed work to the Java-capable testing agents. Do not implement tests or run suites unless requested. Use `../RWA/.claude/skills/tap-test-plan/SKILL.md` as the source workflow and adapt its Playwright TS test paths to the Gherkin features under `test/features`.
