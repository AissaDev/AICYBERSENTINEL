# Deployment Security Baseline

**Status:** Required operational guidance for the v0.1 preview. This is not a production certification.

## Local Compose posture

The supplied Compose file is for a developer workstation:

- API and PostgreSQL ports bind to loopback (127.0.0.1), not every network interface.
- PostgreSQL and administrative API secrets must be supplied explicitly; the Compose file has no shared default password.
- The API container runs as a non-root user.
- The PostgreSQL volume persists local state and is not encrypted by this project.

Do not expose the development Compose stack directly to the public internet.

## Shared and production deployments

Before exposing the service to other machines:

1. Terminate TLS at a maintained reverse proxy or ingress. Agent signatures provide request authenticity, not transport confidentiality.
2. Restrict administrative endpoints to a management network or VPN. The initial shared admin key is a preview mechanism, not a substitute for enterprise IAM, per-user attribution or MFA.
3. Store the database password and admin key in a managed secret store. Rotate credentials and keep them out of source control, container images, shell history and logs.
4. Apply rate limits and abuse controls to agent registration, proof verification and event intake at a reverse proxy or WAF. The preview has no distributed rate limiter.
5. Restrict database ingress to the API service, enforce least privilege for database accounts, and maintain tested backups.
6. Configure log access, monitoring, alert routing, incident response and clock synchronization.
7. Review the actual data flows, lawful basis, notices, processor arrangements, retention, data-subject rights and any DPIA requirement with the deploying organization's privacy team.

## Request contract and data minimization

- Event bodies are capped at 16 KiB before JSON parsing.
- Unknown JSON properties are rejected. The event schema does not accept prompts, model output or arbitrary customer content.
- Public keys are stored; agent private keys remain with their operators.
- Declared capabilities are metadata. An administrator must explicitly grant a capability before a protected operation is permitted.
- Alerts reference source events. Alert retention is constrained not to outlive the evidence retention period.

## Continuous security checks

The repository runs CodeQL analysis for Java and Python, dependency review on pull requests, Trivy filesystem reporting, and a critical-vulnerability gate for the backend container image. See the [continuous scanning guide](CONTINUOUS-SECURITY-SCANNING.md). These checks reduce risk but do not replace manual review, penetration testing or an independent security assessment.

## Residual limitations

The current preview does not provide a production gateway, distributed rate limiting, enterprise identity management, global federation, complete traffic inspection, automated containment or a GDPR compliance guarantee. It should be deployed as one control within a broader security architecture, never as the only protection.
