# AICyberSentinel

<p align="center">
  <img src="docs/assets/aicybersentinel-hero.svg" alt="AICyberSentinel — protecting AI agents, business systems and data" width="100%" />
</p>

<p align="center">
  <strong>Securing the AI ecosystem. One agent at a time.</strong><br />
  An source-available initiative for AI agent identity, access control, security monitoring and privacy-aware threat detection.
</p>

<p align="center">
  <img alt="License: MITNC-1.0" src="https://img.shields.io/badge/License-MITNC--1.0-red.svg" />
  <img alt="Specifications: CC BY 4.0" src="https://img.shields.io/badge/Specs-CC%20BY%204.0-lightgrey.svg" />
  <img alt="Status: v0.1.0-rc.1 preview" src="https://img.shields.io/badge/Status-v0.1.0--rc.1%20preview-orange.svg" />
</p>

## Why AICyberSentinel?

Cyberattacks threaten the systems, identities and data that organizations depend on. AI agents add a new layer of exposure: they can call tools, access APIs, process sensitive information and interact with other agents—sometimes with permissions or behavior that are difficult to observe.

AICyberSentinel aims to give organizations an open, interoperable security foundation to identify agents, verify their identities, constrain what they can do, observe security-relevant activity and investigate suspicious behavior. Our goal is to help businesses strengthen cyber resilience and protect sensitive information, including personal data.

> **Our mission:** build practical, transparent and privacy-aware safeguards for an ecosystem where AI agents are becoming part of everyday business operations.

## The product vision

<p align="center">
  <img src="docs/assets/agentshield-dashboard.webp" alt="Illustrative AICyberSentinel AgentShield dashboard concept showing AI agent inventory, topology, health and risk indicators" width="100%" />
</p>

<p align="center"><em>Conceptual interface. Agent names, health indicators, traffic values and topology are illustrative mock data, not live telemetry or a claim that every capability is implemented.</em></p>

The intended operator experience is to discover and inventory AI agents, understand their interactions, assess security signals, monitor activity and support accountable investigation.

## How the security workflow fits together

<p align="center">
  <img src="docs/assets/aicybersentinel-ecosystem.svg" alt="AICyberSentinel workflow: agent registration, authorization, security monitoring and accountable response" width="100%" />
</p>

<p align="center"><em>Illustrative architecture and product direction. See the implementation scope for what is available today.</em></p>

## A connected AI-agent ecosystem

<p align="center">
  <img src="docs/assets/aicybersentinel-agent-topology.webp" alt="Illustration of multiple AI agents, tools and business systems connected through AICyberSentinel security monitoring" width="100%" />
</p>

<p align="center"><em>Conceptual topology for illustration. It does not represent live monitoring coverage or production integrations.</em></p>

## What we are building

| Capability | Purpose |
|---|---|
| Agent identity | Know which agent key is connecting and the opaque operator reference it declares; this preview does not independently verify legal operator identity. |
| Agent SDK | Integrate Python agents using local Ed25519 keys, signed policy checks and security-event requests. |
| Registration and lifecycle | Track enrollment, verification, suspension and revocation. |
| Access control | Signed agent requests receive explicit authorization decisions; the reference SDK gateway wrapper blocks ungranted tool callables only when the agent routes calls through that wrapper. |
| Security monitoring | Collect structured security signals without collecting full prompts by default. |
| Threat detection | Apply explainable baseline rules and highlight suspicious patterns with evidence and uncertainty. |
| Audit and response | Help teams investigate events and make accountable response decisions. |
| Privacy by design | Minimize data, control retention and keep sensitive content out of the registry. |

## First milestone: v0.1.0-rc.1 preview

The first public preview includes a self-hostable agent registry, cryptographic proof of key possession, signed tool-authorization requests with explicit ALLOW/DENY decisions, a reference Python gateway wrapper, structured security-event intake, explainable detection alerts, audit records, PostgreSQL persistence, automated tests and a minimal read-only AgentShield operator console.

- [Python SDK](sdk/python/README.md)
- [Run the end-to-end demo](sdk/python/examples/README.md)
- [Detection rules](docs/detection/RULES.md)
- [v0.1.0 product scope](docs/product/V0.1-SCOPE.md)
- [Implementation architecture](docs/architecture/DECISIONS-V0.1.md)
- [Agent gateway and policy enforcement](docs/architecture/AGENT-GATEWAY.md)
- [Release readiness checklist](docs/release/RELEASE-CHECKLIST.md)
- [Backend quick start](backend/README.md)
- [AgentShield console guide](docs/operations/AGENTSHIELD-CONSOLE.md)
- [Deployment security baseline](docs/operations/DEPLOYMENT-SECURITY.md)
- [Operations runbook: backup, restore, upgrades and incidents](docs/operations/OPERATIONS-RUNBOOK.md)
- [v0.1.0-rc.1 preview candidate release notes](docs/release/RELEASE-NOTES-v0.1.0-preview.md)
- [Continuous security scanning](docs/operations/CONTINUOUS-SECURITY-SCANNING.md)

## Privacy and GDPR

Privacy is an engineering requirement, not a marketing badge. The baseline avoids collecting prompts and model conversations by default, keeps private keys with the agent operator, minimizes event data and supports configurable retention.

The organization deploying the platform remains responsible for its GDPR obligations, including lawful basis, transparency, retention, data-subject rights and any required impact assessment. AICyberSentinel does not certify GDPR compliance.

Read the [data protection baseline](docs/privacy/DATA-PROTECTION.md).

## Security principles

- **No blind trust:** registration proves an identity relationship, not that an agent is safe.
- **Least privilege:** authenticated agents do not automatically receive permission to act.
- **Fail closed:** protected operations reject invalid, unknown, expired or revoked credentials.
- **Privacy-aware telemetry:** collect the minimum security evidence needed.
- **Human accountability:** high-impact containment decisions require explicit policy and appropriate oversight.
- **Open review:** security assumptions, limitations and design decisions should be visible.

## Project status and limitations

AICyberSentinel is an early-stage, experimental source-available initiative. It is not yet a production-ready security product, a recognized international standard, a global registration authority or a certification scheme. No system can guarantee detection or prevention of every cyberattack. Do not rely on early prototypes as the only protection for production systems.

The current preview does not inspect all tool traffic or monitor activity that bypasses integrations. The Python gateway wrapper can be bypassed if an agent calls tools directly; production enforcement must be placed at the tool/API boundary and direct egress must be restricted. The preview does not automatically block arbitrary production actions or certify GDPR compliance. See the [v0.1.0 scope](docs/product/V0.1-SCOPE.md).

## Contributing and security reports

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

- Original project source code: [MIT + NO CLAUDE License (MITNC-1.0)](LICENSE), a source-available custom license (not OSI-approved source-available).
- Normative specifications and documentation: [MIT + NO CLAUDE License (MITNC-1.0)](specification/LICENSE).

The specification materials are also distributed under MITNC-1.0. Third-party components retain their own licenses. Third-party components retain their own licenses. These licenses do not grant rights to the project name, logo or trademarks.

---

<p align="center"><strong>source-available. Global collaboration. A safer AI ecosystem.</strong></p>

## Project discovery

AICYBERSENTINEL is an source-available AI cybersecurity and threat-monitoring project exploring detection, analysis and reporting of suspicious activity in AI-enabled environments. It focuses on security observability, agent and model risk signals, threat intelligence workflows and explainable alerts. Project capabilities and maturity should be assessed from the implemented modules and tests; it should not be treated as a certified intrusion detection or prevention system.

<!-- search-discovery-summary -->
