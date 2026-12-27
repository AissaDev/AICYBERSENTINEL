# Roadmap

This roadmap describes the current implementation state and the work still required. A checked item means a repository artifact or automated test exists; it does not imply independent certification or production readiness.

## Phase 0 — Public project foundation

- [x] Establish public repository and open-source licensing.
- [x] Document project goals, design principles and maturity status.
- [x] Add contribution, security-reporting and interim governance guidance.
- [x] Publish initial architecture, threat-model and privacy/data-protection drafts.

## Phase 1 — Threat model and requirements

- [x] Identify core assets, trust boundaries, attacker profiles and initial abuse cases.
- [x] Map agent registration, verification, suspension and revocation lifecycle.
- [x] Document privacy requirements, data minimization, non-goals and residual risks.
- [ ] Obtain independent review from external security practitioners and privacy specialists.

## Phase 2 — Agent identity and registration preview

- [x] Generate stable agent identifiers and Ed25519 public-key identities.
- [x] Verify key possession with short-lived, single-use challenges.
- [x] Enforce challenge locking and test concurrent proof submissions against PostgreSQL.
- [x] Document public metadata and self-declared operator-reference limitations.
- [ ] Define independently verified organization/operator identity and registrar delegation for a future profile.
- [ ] Define key rotation, recovery and interoperable revocation/status distribution.

## Phase 3 — Authorization and security observability preview

- [x] Separate declared capabilities from administrator-granted capabilities.
- [x] Add signed authorization requests and explicit ALLOW/DENY decisions.
- [x] Record denied tool authorization as a security event and audit action.
- [x] Add signed event intake, replay protection, strict schemas and request-size limits.
- [x] Add explainable rule-based alerts, audit history and retention cleanup.
- [ ] Add enforcement integrations at real tool/API/network boundaries so policies cannot be bypassed by direct access.
- [ ] Add distributed rate limiting, richer event correlation and configurable response workflows.

## Phase 4 — Reference implementation and controlled preview

- [x] Build Java/Spring Boot registry and PostgreSQL persistence.
- [x] Build Python SDK, encrypted local key support and cooperative gateway wrapper.
- [x] Build read-only AgentShield console and synthetic end-to-end demo.
- [x] Add Docker Compose, automated tests, CodeQL, Trivy and OpenAPI validation.
- [x] Document backup, restore, upgrade, deployment and incident-response procedures.
- [ ] Complete external penetration testing and independent security assessment.
- [ ] Add browser-level UI tests and additional SDKs/integrations.
- [ ] Validate upgrade and restore drills in a representative deployment.

## Phase 5 — Interoperability and accountable governance

- [ ] Publish a versioned interoperable protocol specification.
- [ ] Test independent registry and gateway implementations.
- [ ] Define conformance tests and transparent assurance criteria.
- [ ] Establish accountable, representative long-term project and trust governance.
- [ ] Evaluate independent stewardship options.

## Release principles

- Registration is not a safety certification.
- A detection result is not proof of malicious intent.
- No production-readiness claim without documented testing and independent review.
- Breaking protocol changes require versioning and migration guidance.
