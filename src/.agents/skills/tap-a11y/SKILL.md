---
name: tap-a11y
description: Audit RWA UI accessibility against WCAG with manual checks and approved Java Playwright regression coverage.
---

# Accessibility audit

Consult `../RWA/.claude/skills/tap-a11y/SKILL.md`, shared RWA memory, and actual Java UI page objects/tests. Audit only the requested screens. Check keyboard operation and focus order/visibility, accessible names and labels, form error announcements, contrast, zoom/reflow, and relevant WCAG criteria. Report evidence, affected users, severity, and suggested component fix.

For automation, inspect `pom.xml` and existing dependencies first. The Java suite uses Playwright and Cucumber; do not assume axe is installed or add it without approval. Present the proposed test/dependency changes and wait for approval. Keep manual findings distinct from automated scan results.
