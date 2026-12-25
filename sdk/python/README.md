# AICyberSentinel Python SDK

The Python SDK provides Ed25519 identity management, registration proof-of-possession and signed security-event submission for the v0.1 API.

## Install

From this directory:

    python -m pip install .

For development and tests:

    python -m pip install -e ".[test]"
    pytest

## Register an agent

    from getpass import getpass
    from aicybersentinel import AgentClient, AgentIdentity

    client = AgentClient("http://localhost:8080")
    identity = AgentIdentity.generate()
    password = getpass("Private-key file password: ").encode("utf-8")
    identity.save_pem("./secrets/agent-ed25519.pem", password=password)

    registration = client.register(
        identity=identity,
        display_name="Inventory assistant",
        operator_reference="org-example-inventory",
        declared_capabilities=["read:inventory", "submit:security-events"],
    )

    agent_id = registration["agentId"]
    client.verify(agent_id, identity, registration["signingMessage"])

The private key is generated locally, encrypted with a passphrase when saved, and never sent to the registry. Protect the passphrase and key file; do not commit either to source control. For stronger protection, use an operating-system key store or managed key service.

## Administrator grant

Declared capabilities are descriptive metadata, not permissions. An administrator must explicitly grant submit:security-events through the protected admin API before this agent can submit events. See the [backend administration guide](../../backend/README.md).

## Enforce tool permissions with AgentGateway

Use the reference wrapper to request a signed authorization decision before invoking a local tool callable:

    from aicybersentinel import AgentGateway

    gateway = AgentGateway(client, agent_id, identity)
    result = gateway.invoke(
        "tools:inventory:read",
        "tool:inventory",
        lambda: "inventory result",
    )

The wrapper invokes the callable only when the server returns `ALLOW`. An administrator must first grant the capability to the agent; declared capabilities alone are not sufficient. A `DENY` decision raises `PermissionError` and the server records a `TOOL_ACCESS_DENIED` security event. The server checks administrator-granted capabilities, not the agent's self-declared capabilities.

**Important limitation:** this is an SDK reference wrapper, not a network proxy or sandbox. An agent can bypass it if it can call tools directly. Production enforcement must be placed at the tool/API boundary and direct egress must be restricted.

## Submit a security event

    from datetime import datetime, timezone

    result = client.submit_event(
        agent_id=agent_id,
        identity=identity,
        event_type="TOOL_ACCESS_DENIED",
        occurred_at=datetime.now(timezone.utc),
        severity="HIGH",
        resource_reference="tool:inventory-export",
    )

The SDK signs the exact UTF-8 JSON bytes sent over the wire, including a timestamp, one-time nonce, HTTP method, path and SHA-256 body digest. The server rejects stale timestamps and replayed nonces.

## End-to-end local demo

To populate the AgentShield console with a real demo identity and a synthetic security signal, follow [examples/README.md](examples/README.md). The script uses an encrypted local key file and an administrator key from the environment; it does not send prompts or exploit payloads.

## Privacy and operational notes

- Use opaque operator and resource references; never put personal data, prompts, secrets or customer content in public metadata.
- Event submissions should contain security metadata only. The v0.1 event contract does not need prompts or model outputs.
- Configure TLS and a suitable timeout in production.
- The SDK does not implement retries for signed event submissions because retrying with the same nonce would be rejected. Create a fresh request and signature for a retry.
- The SDK is an early preview and does not guarantee that an agent is safe or that an organization is GDPR compliant.
