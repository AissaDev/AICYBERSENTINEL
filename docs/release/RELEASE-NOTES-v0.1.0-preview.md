# AICyberSentinel v0.1.0-preview

<badge>Candidate for project-owner review — not published</badge>

**Release state:** Preview candidate  
**Target:** Self-hosted development and controlled pilot environments  
**Repository:** [AissaDev/AICYBERSENTINEL](https://github.com/AissaDev/AICYBERSENTINEL)

## What this preview delivers

AICyberSentinel v0.1.0-preview is a first runnable reference implementation of an AI-agent identity and security-event workflow.

- **Agent registry:** register agent identities and track PENDING, ACTIVE, SUSPENDED and REVOKED lifecycle states.
- **Proof of possession:** verify control of an Ed25519 private key using a short-lived, single-use challenge.
- **Capability administration:** keep declared capabilities separate from administrator-granted capabilities; support revoking every grant.
- **Signed event intake:** authenticate active agents, verify signed request metadata, reject replayed nonces and cap signed request bodies at 16 KiB before JSON parsing.
- **Tool authorization:** evaluate signed agent requests against granted capabilities and return explicit ALLOW or DENY decisions.
- **Python SDK:** create and encrypt local Ed25519 identities, register agents, sign event and authorization requests, and use the cooperative AgentGateway wrapper.
- **Detection and audit:** generate explainable rule-based alerts from submitted security signals and retain queryable lifecycle audit history.
- **AgentShield console:** provide a read-only operator view of registered agents and alerts behind the administrator key.
- **Operations:** provide Docker Compose deployment, health checks, retention controls, backup/restore/upgrade guidance and incident-response notes.

## Quick start

Requirements: Docker with Docker Compose. From the repository root:

```bash
export POSTGRES_PASSWORD="$(openssl rand -hex 32)"
export AICYSENTINEL_ADMIN_API_KEY="$(openssl rand -hex 32)"
docker compose up --build -d
```

Open [http://localhost:8080](http://localhost:8080) and connect using the administrator key set above. The Compose ports bind to loopback for local development.

For the synthetic end-to-end agent walkthrough, follow [the Python demo guide](../../sdk/python/examples/README.md). For configuration, backup, restore, upgrades and incident handling, see the [operations runbook](../operations/OPERATIONS-RUNBOOK.md).

## Security and privacy boundaries

This preview is a starting control, not a complete cyber-defence platform.

- Ed25519 proof of possession verifies control of a private key corresponding to a registered public key. It does **not** independently verify the legal identity of the operator, model provenance, or the agent's safety.
- The operator reference is self-declared and opaque in this preview.
- The Python AgentGateway wrapper is cooperative enforcement, not a network proxy or sandbox. An agent can bypass it if direct tool access remains available.
- The platform sees only events and tool/API paths instrumented by a deployment. It cannot inspect traffic that bypasses those integrations or promise detection of every attack.
- Detection results are rule-based signals, not proof of malicious intent. The preview does not autonomously block arbitrary production traffic.
- Administrative access uses one shared administrator key; enterprise IAM, per-user roles, SSO and MFA are not included.
- Distributed rate limiting, global federation, independent certification, full SOC/SIEM functionality and external security audit are not included.
- AICyberSentinel does not certify GDPR compliance. The deploying organization remains responsible for purposes, lawful basis, notices, processor arrangements, retention, data-subject rights, transfers and DPIA assessment where applicable.

Do not expose the local Compose stack directly to the internet. Follow the [deployment security baseline](../operations/DEPLOYMENT-SECURITY.md) before any shared deployment.

## Validation expected for this candidate

The release candidate is intended to pass:

- Java 21 / Spring Boot backend unit and integration tests.
- PostgreSQL migration and concurrent proof-of-possession tests.
- Python SDK signature, authorization and gateway tests.
- Docker Compose end-to-end demo.
- OpenAPI semantic lint and Markdown quality checks.
- CodeQL analysis and Trivy source/container scans.

The exact result for the candidate commit is visible in [GitHub Actions](https://github.com/AissaDev/AICYBERSENTINEL/actions). A passing pipeline is necessary but does not replace independent security review or operational acceptance testing.

## Visual overview

See the repository [README](../../README.md) for the product illustrations, AgentShield dashboard concept and agent ecosystem topology. Those visuals are illustrative; mock values and topology are not live telemetry.

## Approval status

This document is a candidate release note for review. No public release tag or binary release is created by this change. The project owner should validate the preview in a controlled environment before the maintainers mark v0.1.0-preview as approved or begin v0.2 work.
