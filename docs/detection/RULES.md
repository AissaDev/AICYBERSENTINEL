# v0.1 Rule-Based Detection

**Status:** Initial deterministic rules; not a threat-intelligence feed or autonomous response engine.

## Detection model

The v0.1 service evaluates authenticated, agent-reported security events and creates explainable alerts. Each alert contains a rule identifier, severity, concise rationale, timestamp, and a reference to the source event. Alerts are cues for investigation, not proof that an attack occurred or that an agent acted maliciously.

## Initial rules

| Rule ID | Trigger | Alert |
|---|---|---|
| HIGH_SEVERITY_EVENT | Any event reported with HIGH or CRITICAL severity | Preserve the reported severity and link the event as evidence |
| SUSPICIOUS_AGENT_SIGNAL | Event type is PROMPT_INJECTION_DETECTED, DATA_EXFILTRATION_SUSPECTED, UNAUTHORIZED_TOOL_CALL, or AGENT_POLICY_VIOLATION | HIGH alert identifying the reported signal |
| REPEATED_ACCESS_DENIALS | At least five AUTH_FAILURE or TOOL_ACCESS_DENIED events from one agent in a rolling five-minute window | HIGH alert for repeated access denials |

The service suppresses duplicate alerts for the same agent and rule during a five-minute cooldown. Alert records are retained for the configured alert retention period (365 days by default).

## Evidence and limitations

- The source is an authenticated agent report. A compromised agent can lie, omit events, or fabricate signals.
- Authentication establishes control of a registered key; it does not prove that the reported event is true.
- Rule thresholds are initial defaults and may produce false positives or false negatives.
- No prompt, model response, user content, or arbitrary event payload is stored as alert evidence.
- The system does not yet inspect tool traffic independently, observe events that bypass integrations, correlate across multiple agents, or automatically block actions.
- High-impact response remains a human/operator decision.

## Safe extension requirements

New rules must have a stable identifier, precise event contract, rationale, evidence source, false-positive considerations, tests for positive and negative cases, privacy review, and documented cooldown/retention behavior. Do not label an alert as a confirmed incident without independent evidence.
