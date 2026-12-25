# Agent Gateway and Policy Enforcement

**Status:** v0.1 reference capability; not a network-level enforcement proxy.

## Request flow

1. An agent has a registered Ed25519 identity and is ACTIVE.
2. An administrator grants a minimal capability set. Self-declared capabilities are not grants.
3. Before invoking a protected local tool, the agent uses the Python `AgentGateway` wrapper.
4. The SDK sends a signed authorization request containing the agent ID, timestamp, one-time nonce, HTTP method, exact path and SHA-256 digest of the exact JSON body.
5. The registry verifies identity, signature, timestamp and replay protection, then checks the administrator-granted capability.
6. The API returns ALLOW or DENY. A denied request is recorded as a `TOOL_ACCESS_DENIED` security event and an audit action.
7. The SDK invokes the local tool callable only for ALLOW. For DENY it raises `PermissionError` and does not invoke the callable. The decision is point-in-time; the actual tool server should re-check authorization at its own boundary for high-impact operations.

## Capability semantics

Capabilities are opaque, case-sensitive identifiers such as `tools:inventory:read`. The registry does not infer grants from agent metadata. An administrator replaces the full grant set through the protected admin API. An empty set revokes all capabilities.

## Security properties

- Signed request bodies bind the decision request to the exact content and endpoint.
- Timestamp windows and one-time nonces reduce replay risk.
- The same nonce store is shared with signed security-event submissions.
- Unknown JSON properties are rejected.
- Authorization requests are bounded to 16 KiB before JSON parsing.
- A denied capability is an explicit policy result, not an authentication failure.
- Denials are recorded server-side, even if an agent does not submit its own event.

## Critical limitation

The SDK wrapper is cooperative enforcement. It protects only tool calls routed through `AgentGateway`; a malicious or compromised agent can bypass it if it has another direct path to the tool or network. This v0.1 component is not a sandbox, transparent proxy, host monitor or complete agent firewall.

For production, enforce policy at the actual tool/API boundary, restrict direct egress, authenticate the calling workload independently, and monitor all supported integration paths. Do not rely on an SDK wrapper as the only control.

## Privacy

The authorization request contains only a capability and optional opaque resource reference. It must not include prompts, model output, customer records or secrets. The denial event records metadata only.
