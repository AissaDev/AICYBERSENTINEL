# ADR-003: Registration is not certification

- **Status:** Proposed
- **Date:** 2026-12-25

## Context

A registry may help identify an agent, its controller, and its declared capabilities. Users could incorrectly interpret a registered status as proof that the agent is harmless, secure, compliant, or trustworthy.

## Decision

Treat registration as an identity and lifecycle mechanism only. It must not be described as a guarantee of safe behavior or a blanket trust endorsement.

Any future assurance or certification program must be separate, optional, based on published criteria, independently assessed, time-bounded, revocable, and governed with transparent appeals and conflict-of-interest controls.

## Consequences

Interfaces and documentation must use precise status labels. Trust decisions remain contextual and must combine identity, authorization, runtime evidence, and organizational risk policy.
