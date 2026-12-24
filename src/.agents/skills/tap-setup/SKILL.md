---
name: tap-setup
description: Diagnose or prepare the Java test toolchain from the actual Maven project configuration.
---

# Set up Java testing

Inspect `pom.xml`, Java version requirements, Maven availability, Playwright browser requirements, and the project configuration before recommending setup. Prefer diagnostics first. Installing tools/dependencies, downloading browsers, or changing machine configuration requires an explicit user request. Never reuse RWA Node/Yarn setup instructions for this Java project.

Consult `../RWA/.claude/skills/tap-setup/SKILL.md` only for transferable setup principles. Report exact prerequisites and commands from current project files; do not run tests unless requested.
