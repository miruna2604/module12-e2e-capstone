---
name: tap-run
description: Start or stop local RWA services when explicitly requested, with health checks and clear process reporting.
---

# Run local services

Inspect project scripts and service configuration to identify the supported way to start the RWA UI/API. Do not guess commands from the TypeScript project. Starting or stopping services is an external side effect: do it only when the user requests it. Never kill unrelated processes. After startup, verify the requested local health endpoints and report which processes/ports are active. Do not reset application data unless separately authorized.
