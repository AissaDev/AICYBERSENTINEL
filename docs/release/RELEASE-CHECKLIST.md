# v0.1.0 Release Readiness Checklist

## Product and functionality

- [ ] Agent registration and lifecycle work end to end.
- [ ] Proof-of-possession verification uses Ed25519 and replay-resistant challenges.
- [ ] Event intake authenticates active identities.
- [ ] Authorization and policy outcomes are explicit and tested.
- [ ] Audit events are recorded and queryable.
- [ ] Data retention and deletion behavior is documented.

## Quality and security

- [ ] Unit tests pass.
- [ ] Integration tests pass against PostgreSQL.
- [ ] Python SDK tests pass and verify the exact bytes signed for event submission.
- [ ] Negative tests cover invalid signatures, replay, expiry, revoked identities, malformed data, and oversized payloads.
- [ ] Dependency and container scanning have no unresolved critical/high findings, or exceptions are documented and accepted.
- [ ] No secrets or personal/customer data are committed.
- [ ] Threat model and privacy/data map are reviewed.
- [ ] Limitations and residual risks are documented.

## Operations and documentation

- [ ] Fresh-clone build succeeds.
- [ ] Docker Compose deployment succeeds.
- [ ] Health/readiness endpoints behave correctly.
- [ ] OpenAPI contract matches implementation.
- [ ] Quick-start and configuration reference are complete.
- [ ] Backup, restore, upgrade, and incident-response notes exist.

## Release

- [ ] CI is green on the release candidate commit.
- [ ] Version and changelog are updated.
- [ ] Release artifacts and checksums are generated.
- [ ] Release notes state preview status and known limitations.
- [ ] Project owner has reviewed and approved v0.1.0.
