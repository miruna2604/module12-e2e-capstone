---
name: tap-scan
description: Refresh or inspect RWA route, UI, and Java test coverage knowledge, reporting drift and gaps.
---

# Scan test coverage

Inspect actual Java tests, clients, models, page objects, backend routes, and OpenAPI. Compare changed routes and UI flows against implemented tests; identify missing or stale coverage with source references. Read `../RWA/tap26/knowledge/generated/` as context, but do not hand-edit generated RWA files.

If asked to refresh generated knowledge, first inspect the generator and its outputs; report its effects before running it. Keep Java coverage notes in the Java project location when requested. Consult `../RWA/.claude/skills/tap-scan/SKILL.md` for the original inventory workflow; do not assume its TypeScript inventory is the Java inventory.
