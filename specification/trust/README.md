# Trust and Verification — Workstream

**Status:** Draft workstream.

Identity, authentication, authorization, reputation, assurance, and behavioral safety are different concepts and must remain distinct.

## Concepts to define

- Trust anchors and key discovery.
- Delegated registrars and constrained authority.
- Signature and statement verification.
- Credential expiry, rotation, suspension, and revocation.
- Policy inputs and decision outputs.
- Cache validity and stale status handling.
- Assurance evidence and limitations.

## Core rule

A valid signature proves that a statement was signed by the holder of a corresponding key, subject to key custody and trust assumptions. It does not prove that the statement is true, that the signer is benign, or that the agent's future behavior is safe.
