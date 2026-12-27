# Data Protection and Privacy Baseline

**Status:** Engineering requirements for the v0.1 preview; not legal advice or a compliance certification.

## Principles

AICyberSentinel should help organizations protect systems without becoming an unnecessary repository of sensitive business data. Apply privacy by design and by default, purpose limitation, data minimization, access control, retention limits, security, and accountability.

## Data categories

| Category | v0.1 purpose | Default handling |
|---|---|---|
| Agent identifier | Link events to a registered agent | Store a random stable identifier |
| Operator reference | Internal link declared by the deploying operator | Store an opaque self-declared non-personal reference; it is not independently verified identity evidence and is never exposed in public agent metadata |
| Public key | Verify proof of possession and authenticate events | Store public key only; private keys remain with the operator |
| Declared capabilities | Support policy decisions | Store only declared capability identifiers |
| Challenge nonce and expiry | Verify key possession | Short-lived, single-use; do not retain longer than needed |
| Security event metadata | Detect and investigate suspicious activity | Minimize fields; validate and limit size |
| Alert metadata | Present rule matches and evidence references | Store rule ID, severity, rationale, source event ID and timestamp; do not copy raw payloads |
| Prompt/model content | Not required for baseline operation | Do not collect by default |

## Engineering controls

- Do not log authorization headers, private keys, tokens, prompts, model outputs, or raw request bodies by default.
- Enforce TLS at deployment boundaries; document reverse-proxy requirements.
- Restrict database credentials and administrative access.
- Provide configurable retention and deletion procedures for event data; initial defaults are 90 days for security events and linked alerts, 1 day for request nonces, 1 day after challenge expiry, and 365 days for audit events.
- Delete alerts before their source events so evidence references do not prevent event retention cleanup.
- Treat backups and database snapshots under a separate documented retention policy.
- Use pseudonymous identifiers where practical.
- Document what is collected, why, where it is stored, who can access it, and how long it is retained.
- Make telemetry opt-in or explicitly configurable by the deploying organization.
- Separate security event evidence from personal data wherever possible.
- Keep sample data synthetic.
- Treat agent display names and resource references as public metadata: never put personal data, prompts, secrets, or confidential business details in them.

## GDPR accountability

The deploying organization must determine its role, purposes, lawful basis, notices, processor arrangements, retention, data-subject rights handling, international transfers, and whether a DPIA is required. AICyberSentinel does not determine these facts automatically and cannot certify GDPR compliance.

Before production use, organizations should review the actual deployment and consult their privacy/legal specialists where appropriate.
