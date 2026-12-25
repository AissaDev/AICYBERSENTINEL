# AICyberSentinel

<p align="center">
  <img src="docs/assets/aicybersentinel-hero.svg" alt="AICyberSentinel — protecting AI agents, business systems and data" width="100%" />
</p>

<p align="center">
  <strong>Securing the AI ecosystem. One agent at a time.</strong><br />
  An open-source initiative for AI agent identity, access control, security monitoring and privacy-aware threat detection.
</p>

<p align="center">
  <img alt="License: Apache 2.0" src="https://img.shields.io/badge/Code-Apache--2.0-blue.svg" />
  <img alt="Specifications: CC BY 4.0" src="https://img.shields.io/badge/Specs-CC%20BY%204.0-lightgrey.svg" />
  <img alt="Status: early preview" src="https://img.shields.io/badge/Status-early%20preview-orange.svg" />
</p>

## AgentShield dashboard — product vision

<p align="center">
  <img src="https://raw.githubusercontent.com/AissaDev/AICYBERSENTINEL/main/docs/assets/agentshield-dashboard.webp" alt="AICyberSentinel dashboard concept showing discovered AI agents, agent topology, health and risk states, monitoring and data flows" width="100%" />
</p>

<p align="center"><em>Conceptual interface. Agent names, health indicators, traffic values and topology are illustrative mock data, not live telemetry or a claim that every capability is implemented.</em></p>

This visual illustrates the intended operator experience: discover and inventory AI agents, understand their interactions, assess risk signals, monitor activity and support accountable investigation. The actual implemented scope and delivery status remain defined by the milestones and project status below.

## Why AICyberSentinel?

Cyberattacks are increasingly targeting the systems, identities and data that organizations depend on. AI agents add a new layer of exposure: they can call tools, access APIs, process sensitive information and interact with other agents—sometimes with permissions or behavior that are difficult to observe.

AICyberSentinel aims to give organizations an open, interoperable security foundation to identify agents, verify their identities, constrain what they can do, observe security-relevant activity and investigate suspicious behavior. The goal is to help businesses strengthen their cyber resilience and protect sensitive information, including personal data.

> **Our mission:** build practical, transparent and privacy-aware safeguards for an ecosystem where AI agents are becoming part of everyday business operations.

## What we are building

| Capability | Purpose |
|---|---|
| Agent identity | Know which agent is connecting and who operates it. |
| Agent SDK | Integrate Python agents using local Ed25519 keys and signed security-event requests. |
| Registration and lifecycle | Track enrollment, verification, suspension and revocation. |
| Access control | Apply explicit, least-privilege permissions to protected operations; declared capabilities never grant access by themselves. |
| Security monitoring | Collect structured security signals without collecting full prompts by default. |
| Threat detection | Apply explainable baseline rules and highlight suspicious patterns with evidence and uncertainty—not unsupported claims of intent. |
| Audit and response | Help teams investigate events and make accountable response decisions. |
| Privacy by design | Minimize data, control retention and keep sensitive content out of the registry. |

## First milestone: v0.1.0

The first public preview is intentionally focused. It will target a self-hostable agent registry, cryptographic proof of key possession, a structured security-event intake API, a testable policy baseline, explainable detection alerts, a Python agent SDK, audit records, PostgreSQL persistence and automated tests.

See the [Python SDK](sdk/python/README.md), [detection rules](docs/detection/RULES.md), [v0.1.0 scope](docs/product/V0.1-SCOPE.md), [implementation architecture](docs/architecture/DECISIONS-V0.1.md), [release checklist](docs/release/RELEASE-CHECKLIST.md) and [backend quick start](backend/README.md).

## Privacy and GDPR

Privacy is an engineering requirement, not a marketing badge. The baseline avoids collecting prompts and model conversations by default, keeps private keys with the agent operator, minimizes event data and calls for configurable retention. The organization deploying the platform remains responsible for its GDPR obligations, including lawful basis, transparency, retention, data-subject rights and any required impact assessment. AICyberSentinel does not certify GDPR compliance.

Read our [data protection baseline](docs/privacy/DATA-PROTECTION.md).

## Security principles

- **No blind trust:** registration proves an identity relationship, not that an agent is safe.
- **Least privilege:** authenticated agents do not automatically receive permission to act.
- **Fail closed:** protected operations reject invalid, unknown, expired or revoked credentials.
- **Privacy-aware telemetry:** collect the minimum security evidence needed.
- **Human accountability:** high-impact containment decisions require explicit policy and appropriate oversight.
- **Open review:** security assumptions, limitations and design decisions should be visible.

## Project status

AICyberSentinel is an early-stage, experimental open-source initiative. It is not yet a production-ready security product, a recognized international standard, a global registration authority or a certification scheme. No system can guarantee detection or prevention of every cyberattack. Do not rely on early prototypes as the only protection for production systems.

## Contributing

We welcome security reviews, threat-model feedback, protocol proposals, documentation improvements and implementation contributions. Please read [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md) before contributing or reporting a vulnerability. Never publish secrets, private keys, customer data or exploitable vulnerability details in public issues.

## Repository map

- [Specification workstreams](specification/README.md)
- [Architecture overview](docs/architecture/overview.md)
- [Threat model](docs/threat-model/README.md)
- [Data protection baseline](docs/privacy/DATA-PROTECTION.md)
- [Python agent SDK](sdk/python/README.md)
- [Roadmap](ROADMAP.md)
- [Governance](GOVERNANCE.md)

## Licenses

- Source code: [Apache License 2.0](LICENSE).
- Normative specifications and documentation: [CC BY 4.0](specification/LICENSE).

These licenses do not grant rights to the project name, logo or trademarks.

---

<p align="center"><strong>Open source. Global collaboration. A safer AI ecosystem.</strong></p>

## Agent security dashboard — product vision

<p align="center">
  <img src="docs/assets/aicybersentinel-agent-topology.webp" alt="AICyberSentinel dashboard concept showing discovered AI agents, agent topology, health and risk states, monitoring and data flows" width="100%" />
</p>

<p align="center"><em>Conceptual interface illustrating the intended monitoring experience. Agent names, health indicators, traffic values and topology shown here are illustrative mock data, not live telemetry or implemented product functionality.</em></p>

This visual expresses the product direction: discover and inventory AI agents, understand their interactions, assess risk signals, monitor activity and support accountable investigation. The actual capabilities and delivery status remain defined by the milestones and project status documented in this repository.

## Project vision

<p align="center">
  <img src="docs/assets/aicybersentinel-ecosystem.svg" alt="AICyberSentinel ecosystem: agent registration, authorization, security monitoring and accountable response" width="100%" />
</p>

<p align="center"><em>Illustrative project vision; implementation status and limitations are documented above.</em></p>
