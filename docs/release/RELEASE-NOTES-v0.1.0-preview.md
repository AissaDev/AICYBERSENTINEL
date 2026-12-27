# AICyberSentinel v0.1.0-rc.1

> **Candidate for project-owner review — not published.**

**Release state:** Preview candidate  
**Target:** Self-hosted development and controlled pilot environments  
**Repository:** [AissaDev/AICYBERSENTINEL](https://github.com/AissaDev/AICYBERSENTINEL)

## What this preview delivers

AICyberSentinel v0.1.0-rc.1 is a first runnable reference implementation of an AI-agent identity and security-event workflow.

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

## Validation completed on the main candidate

The merged candidate commit `3606884c6bce29ffaa8a79237fd82c8dbc14201c` passed all five GitHub Actions workflows:

- [Backend CI](https://github.com/AissaDev/AICYBERSENTINEL/actions/runs/51831984018) — Java 21 tests, PostgreSQL integration, Docker image build, critical-container scan and Compose validation.
- [Python SDK CI](https://github.com/AissaDev/AICYBERSENTINEL/actions/runs/51831984074) — SDK tests and example compilation.
- [Documentation checks](https://github.com/AissaDev/AICYBERSENTINEL/actions/runs/51831984058) — OpenAPI YAML, Redocly semantic lint and Markdown lint.
- [CodeQL Security Analysis](https://github.com/AissaDev/AICYBERSENTINEL/actions/runs/51831984036) — Python and Java analysis.
- [Dependency and Filesystem Security](https://github.com/AissaDev/AICYBERSENTINEL/actions/runs/51831984042) — Trivy source and dependency scan.

A passing pipeline is necessary but does not replace independent security review, secret/history review, browser-level acceptance testing, backup/restore drills or operational acceptance testing.

## Visual overview

See the repository [README](../../README.md) for the product illustrations, AgentShield dashboard concept and agent ecosystem topology. Those visuals are illustrative; mock values and topology are not live telemetry.

## Approval status

This document is a candidate release note for review. No public release tag or binary release is created by this change. The project owner should validate the preview in a controlled environment before the maintainers mark v0.1.0-rc.1 as approved or begin v0.2 work.
