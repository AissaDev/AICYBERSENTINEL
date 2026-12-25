# Agent Identity — Workstream

**Status:** Draft workstream; no normative schema has been adopted.

## Questions to resolve

- What is the distinction between an agent, deployment, version, and operator?
- Which identifiers are globally unique, stable, and privacy-preserving?
- How is control of an identity proven?
- How are keys rotated and compromised identities recovered?
- How are model/provider changes represented without creating identity confusion?
- Which metadata is public, restricted, or never collected?

## Initial conceptual model

A future identity statement may link a stable logical agent identifier, deployment/instance identifiers, a responsible operator, public key material or key discovery reference, declared capabilities, supported protocol versions, issuance time, expiry, and lifecycle status.

This is conceptual only. Do not treat it as an approved schema or implement it as a trusted protocol before review.
