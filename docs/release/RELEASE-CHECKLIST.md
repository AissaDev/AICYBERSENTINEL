# v0.1.0 Release Readiness Checklist

## Product and functionality

- [ ] Agent registration and lifecycle work end to end.
- [ ] The end-to-end demo smoke test verifies a real signed event and resulting alerts in the console.
- [ ] Read-only AgentShield console loads real inventory and alert data after admin authentication.
- [ ] Proof-of-possession verification uses Ed25519 and replay-resistant challenges.
- [ ] Concurrent proof submissions cannot consume the same challenge twice.
- [ ] Event intake authenticates active identities.
- [ ] Authorization and policy outcomes are explicit and tested.
- [ ] Signed tool authorization returns ALLOW only for granted capabilities and records DENY decisions.
- [ ] Python AgentGateway does not invoke a tool callable after a DENY decision.
- [ ] Administrators can revoke all granted capabilities.
- [ ] Audit events are recorded and queryable.
- [ ] Data retention and deletion behavior is documented and tested.

## Quality and security

- [ ] Unit tests pass.
- [ ] Integration tests pass against PostgreSQL.
- [ ] Python SDK tests pass and verify exact bytes signed for events and tool authorization.
- [ ] Negative tests cover invalid signatures, replay, expiry, revoked identities, malformed data, null grants, denied tool calls and oversized request bodies.
- [ ] Oversized event bodies are rejected before JSON parsing, including requests without Content-Length.
- [ ] Unknown JSON properties are rejected so unmodeled content cannot enter the API contract.
- [ ] Alert records are deleted before source events and cannot outlive their evidence retention.
- [ ] CodeQL and Trivy checks run on the release candidate; Dependabot is enabled for dependency updates.
- [ ] No unresolved critical/high findings remain, or each accepted exception has a documented rationale, owner and review date.
- [ ] No secrets or personal/customer data are committed.
- [ ] Threat model and privacy/data map are reviewed.
- [ ] Limitations and residual risks are documented.

## Operations and documentation

- [ ] Fresh-clone build succeeds.
- [ ] Docker Compose deployment succeeds with required secrets and loopback-only port bindings.
- [ ] Shared deployments follow the TLS, management-network, secret-store and reverse-proxy rate-limit guidance.
- [ ] Health/readiness endpoints behave correctly.
- [ ] Console uses same-origin API calls, no third-party scripts and no browser storage for admin secrets.
- [ ] OpenAPI contract matches implementation and has no duplicate schema keys.
- [ ] Quick-start and configuration reference are complete.
- [ ] Backup, restore, upgrade, and incident-response notes exist.

## Release

- [ ] CI is green on the release candidate commit.
- [ ] Version and changelog are updated.
- [ ] Release artifacts and checksums are generated.
- [ ] Release notes state preview status and known limitations.
- [ ] Project owner has reviewed and approved v0.1.0.
