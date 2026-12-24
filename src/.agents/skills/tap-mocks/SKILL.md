---
name: tap-mocks
description: Design contract-faithful fixtures, stubs, or test doubles for Java Playwright API and UI tests.
---

# Test doubles and fixtures

Inspect the OpenAPI contract, implementation, Java models, and existing test setup before designing a test double. Prefer existing seams and small deterministic fixtures. Keep mocked responses representative and avoid using mocks where a real service is necessary to prove the behavior.

Present the affected test, setup, expected contract, and files before changing helpers or dependencies; wait for approval. Do not add dependencies without approval. Consult `../RWA/.claude/skills/tap-mocks/SKILL.md` for the original fixture principles, adapting TypeScript helpers to Java.
