# Security Policy

## Project maturity

This repository is an early-stage initiative. There is currently no production service or supported release and no service-level security guarantee. Do not deploy experimental code in production or rely on project proposals as a substitute for an organization's security controls.

## Reporting a vulnerability

**Do not disclose exploitable vulnerabilities, credentials, exploit details, or sensitive logs in public issues or discussions.**

Use GitHub's private vulnerability reporting feature for this repository when available. Otherwise, contact the repository owner privately through GitHub. Include a concise description, affected component or commit, impact, safe reproduction steps, and suggested mitigation.

Please allow maintainers reasonable time to investigate and coordinate a fix before public disclosure. Do not access, modify, or exfiltrate data that does not belong to you.

## Scope and response

The initial scope is limited to this repository's code, specifications, and maintained infrastructure. Third-party products and services are outside the project's control. The project will assess reports and publish advisories when appropriate; response times are not guaranteed during this initial phase.

## Secure development expectations

- Never commit secrets, private keys, access tokens, or real customer data.
- Prefer least privilege and short-lived credentials.
- Validate identities, signatures, authorization, and input at trust boundaries.
- Treat registry responses and agent-supplied metadata as untrusted input.
- Log security-relevant events while minimizing sensitive content.
- Document assumptions, attack surfaces, and residual risks.
