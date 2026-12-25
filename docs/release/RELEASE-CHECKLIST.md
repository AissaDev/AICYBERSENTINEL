# v0.1.0-rc.1 Release Readiness Checklist

**Candidate status:** v0.1.0-rc.1 is prepared for project-owner review but has not been published.

A checked item means the implementation or documentation exists and has passed the corresponding repository check. Final release approval still requires a green pipeline on the exact candidate commit and the project owner's acceptance.

## Product and functionality

- [x] Agent registration, proof verification and lifecycle transitions work end to end.
- [x] The synthetic end-to-end demo submits a signed event and verifies resulting alert records through the administrative API.
- [ ] Browser-level test confirms the read-only AgentShield console loads real inventory and alert data after administrator authentication.
- [x] Proof-of-possession verification uses Ed25519 and replay-resistant, single-use challenges.
- [x] Concurrent proof submissions cannot consume the same challenge twice; a PostgreSQL-backed concurrency test covers this.
- [x] Event intake authenticates active identities and rejects suspended or revoked agents.
- [x] Authorization and policy outcomes are explicit and tested.
- [x] Signed tool-authorization requests return ALLOW only for administrator-granted capabilities and record DENY decisions.
- [x] Python AgentGateway does not invoke a tool callable after a DENY or mismatched authorization response.
- [x] Administrators can revoke all granted capabilities.
- [x] Lifecycle and gateway audit events are recorded and queryable.
- [x] Data retention and deletion behavior is documented and tested.

## Quality and security

- [x] Java unit tests pass.
- [x] Integration tests pass against PostgreSQL, including migration validation and concurrent challenge consumption.
- [x] Python SDK tests verify the exact bytes signed for event and tool-authorization requests.
- [x] Negative tests cover invalid proofs, replay, expired challenges, revoked identities, malformed data, null/empty grants, denied tool calls and oversized request bodies.
- [x] Oversized signed request bodies are rejected before JSON parsing, including requests without Content-Length.
- [x] Unknown JSON properties are rejected so unmodeled content cannot silently enter the API contract.
- [x] Alert records are deleted before source events and cannot outlive their evidence retention.
- [x] CodeQL and Trivy checks run in CI; Dependabot is enabled for dependency updates.
- [ ] Security findings have been reviewed and no unresolved critical/high findings remain, or every accepted exception has a documented rationale, owner and review date.
- [ ] Secret-scanning and repository-history review confirms no secrets or personal/customer data were committed.
- [x] Initial threat model and privacy/data map are documented and maintainer-reviewed.
- [ ] Independent external security and privacy review is complete.
- [x] Limitations and residual risks are documented.

## Operations and documentation

- [x] Fresh-clone backend build and tests succeed in CI.
- [x] Docker Compose deployment succeeds with required secrets and loopback-only port bindings in the end-to-end smoke test.
- [x] Shared-deployment guidance covers TLS, management-network restrictions, secret storage and reverse-proxy rate limits.
- [x] Health/readiness endpoint behavior is checked by the end-to-end smoke test.
- [x] Console code uses same-origin API calls, no third-party scripts and no browser storage for the administrator secret.
- [x] OpenAPI YAML, references and semantic lint pass; public, signed-agent and administrative security requirements are declared.
- [x] Quick-start and configuration reference are documented.
- [x] Backup, restore, upgrade and incident-response notes exist in the operations runbook.
- [ ] Backup restoration and upgrade/rollback procedures have been exercised in an isolated environment.

## Release

- [x] CI is green on the exact final release-candidate main commit `3606884c6bce29ffaa8a79237fd82c8dbc14201c`; backend, Python SDK, documentation, CodeQL and Trivy workflows all passed.
- [x] Runtime, SDK, API and Docker artifact versions are aligned to v0.1.0-rc.1.
- [ ] Final v0.1.0 release tag and checksums are generated after project-owner approval.
- [ ] Release artifacts and checksums are generated.
- [x] Candidate release notes state preview status, installation steps and known limitations.
- [ ] Project owner has reviewed and approved v0.1.0-rc.1.

## Release boundary

This preview is not a production security guarantee, a global agent registry standard, a safety certification or a GDPR compliance certification. It is a runnable reference implementation for controlled evaluation. Do not publish a release or make production-readiness claims until the remaining unchecked items are addressed or explicitly accepted by the project owner.
