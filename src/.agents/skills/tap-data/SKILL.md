---
name: tap-data
description: Analyze RWA data integrity and design boundary or data-driven cases for Java tests.
---

# Data and boundaries

Read `../RWA/tap26/knowledge/data-model.md`, relevant `../RWA/tap26/memory/` entries, backend validators, Java request/response models, and database table validators. Verify entity names and relationships from source rather than assuming the seed description is current.

Report integrity checks with counts and a few relevant identifiers; avoid exposing credentials or personal-looking values. For boundary design, show partition, representative values, expected API/UI behavior, and source evidence. For automated coverage, propose Scenario Outlines with Examples tables using existing clients, steps and data setup; wait for approval before editing. Never reset or mutate the database without explicit user authorization and a warning. Consult `../RWA/.claude/skills/tap-data/SKILL.md` for domain-specific invariants.
