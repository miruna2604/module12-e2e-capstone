---
name: tap-test-cases
description: Design exploratory charters, manual test cases, and Gherkin scenarios grounded in RWA behavior.
---

# Design manual tests

Use real acceptance criteria, UI/API implementation, `../RWA/tap26/memory/`, and current Java test coverage. Apply useful heuristics such as CRUD, equivalence partitions, boundaries, interruptions, roles, privacy, and viewport variation.

Each test case should state identifier, priority, preconditions, data, steps, and one observable expected result. Gherkin should describe user behavior without selectors. Label unexecuted scenarios as not executed; never invent outcomes. Do not mutate shared data or edit automated tests. Consult `../RWA/.claude/skills/tap-test-cases/SKILL.md` for project-specific report conventions.
