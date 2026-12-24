---
name: tap-security
description: Perform a safe, local-only security review of RWA authentication, authorization, validation, and data exposure.
---

# Defensive security review

Follow the rules in `../RWA/.claude/skills/tap-security/SKILL.md`. Keep probes local, minimal, and defensive; do not brute force, fuzz at scale, target third parties, or print secrets. Read implementation and contract first, then demonstrate claims with the smallest request/response evidence. Distinguish confirmed findings from hypotheses and give severity with context.

Propose Java API/UI regression coverage when useful. Do not edit application or test code without the applicable approval; do not reset data unless authorized and necessary, with a warning. Record positive checks as well as findings.
