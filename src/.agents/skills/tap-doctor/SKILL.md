---
name: tap-doctor
description: Diagnose Java/Maven, Playwright browser, and local app prerequisites for the RWA test project.
---

# Diagnose the test environment

Run read-only checks first: inspect Java/Maven versions, `pom.xml`, required local URLs/configuration, and browser availability. Report each finding with command evidence, likely cause, and next step. Do not install, start, kill processes, reset data, or change configuration unless requested. Consult `../RWA/.claude/skills/tap-doctor/SKILL.md` for transferable diagnosis practices, ignoring Node/Yarn-specific checks.
