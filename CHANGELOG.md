# Changelog

All notable changes to AICyberSentinel are documented here.

## Unreleased

Changes after the v0.1.0 preview candidate will be recorded here.

## 0.1.0-preview (candidate for project-owner review; not published)

### Added

- Public project foundation, Apache-2.0 code licensing and CC BY 4.0 specification/documentation licensing.
- Java 21 / Spring Boot agent registry with Ed25519 proof of possession and agent lifecycle management.
- PostgreSQL persistence, Flyway migrations, lifecycle audit history and configurable retention.
- Signed security-event intake with nonce replay protection, timestamp validation, strict JSON contracts and bounded request bodies.
- Administrator-managed capability grants and signed tool-authorization requests with explicit ALLOW/DENY outcomes.
- Python SDK for local Ed25519 identity management, encrypted key files, signed requests and a cooperative AgentGateway wrapper.
- Rule-based security alerts and the read-only AgentShield operator console.
- Docker Compose deployment, GitHub Actions, CodeQL, Trivy and OpenAPI validation.
- Product illustrations, architecture and threat-model drafts, privacy baseline, deployment guidance and operations runbook.

### Security and scope notes

- The preview proves key possession, not legal operator identity or agent safety.
- The Python gateway is cooperative and can be bypassed when direct tool access exists.
- Detection is limited to integrated event sources and does not guarantee attack detection or automatic containment.
- The preview is not a GDPR compliance certification or a production security guarantee.

This candidate has not been published as a GitHub release. The project owner must validate and approve it first.
