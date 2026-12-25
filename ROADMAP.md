# Roadmap

This roadmap is directional. Priorities may change as the threat model and community feedback mature. A milestone is not complete merely because it appears here.

## Phase 0 — Project foundation

- [x] Establish public repository and initial licensing.
- [x] Document project goals, principles, and maturity status.
- [ ] Agree on contribution, security, and decision-making processes.
- [ ] Identify relevant existing standards and avoid unnecessary reinvention.

## Phase 1 — Threat model and requirements

- [ ] Define assets, trust boundaries, attacker profiles, and abuse cases.
- [ ] Map agent lifecycle: creation, registration, ownership change, suspension, revocation, deletion.
- [ ] Define security and privacy requirements, non-goals, and misuse-resistant constraints.
- [ ] Review requirements with external security practitioners.

## Phase 2 — Identity and registration specification

- [ ] Define agent identity and stable identifiers.
- [ ] Define proof of control and ownership.
- [ ] Define registration metadata and data minimization.
- [ ] Define credential/key rotation, compromise, suspension, and revocation.
- [ ] Define delegation and registrar responsibilities.
- [ ] Publish a versioned draft specification.

## Phase 3 — Trust, policy, and observability

- [ ] Define capability and permission vocabulary.
- [ ] Define policy evaluation and enforcement points.
- [ ] Define event and telemetry schema with privacy safeguards.
- [ ] Define detection signal interfaces and evidence handling.
- [ ] Define audit integrity and retention requirements.

## Phase 4 — Reference implementation

- [ ] Build a minimal registry prototype.
- [ ] Build a gateway/policy enforcement prototype.
- [ ] Build a detection pipeline prototype.
- [ ] Add SDK examples and integration tests.
- [ ] Conduct independent security review and threat-based testing.

## Phase 5 — Interoperability and governance

- [ ] Test independent implementations.
- [ ] Publish conformance tests and transparent criteria.
- [ ] Establish accountable, representative governance.
- [ ] Evaluate independent stewardship options.

## Release principles

- Registration is not a safety certification.
- A detection result is not proof of malicious intent.
- No production-readiness claim without documented testing and independent review.
- Breaking protocol changes require versioning and migration guidance.
