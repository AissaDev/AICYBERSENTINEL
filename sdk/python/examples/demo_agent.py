#!/usr/bin/env python3
"""Run a safe, synthetic end-to-end AICyberSentinel demo."""

from __future__ import annotations

import os
import sys
from datetime import datetime, timezone
from getpass import getpass
from pathlib import Path
from urllib.parse import urlparse
from uuid import uuid4

import requests

from aicybersentinel import AgentClient, AgentGateway, AgentIdentity


def validate_base_url(base_url: str) -> None:
    parsed = urlparse(base_url)
    is_local_http = parsed.scheme == "http" and parsed.hostname in {"localhost", "127.0.0.1", "::1"}
    if parsed.scheme != "https" and not is_local_http:
        raise SystemExit("Use HTTPS except for a local localhost/127.0.0.1 demo instance.")


def main() -> int:
    base_url = os.environ.get("AICYSENTINEL_BASE_URL", "http://localhost:8080").rstrip("/")
    admin_key = os.environ.get("AICYSENTINEL_ADMIN_API_KEY")
    if not admin_key:
        raise SystemExit("Set AICYSENTINEL_ADMIN_API_KEY before running this demo.")

    validate_base_url(base_url)
    client = AgentClient(base_url)
    state_dir = Path(__file__).resolve().parent / ".local-demo"
    key_path = state_dir / "agent-ed25519.pem"
    id_path = state_dir / "agent-id.txt"
    operator_path = state_dir / "operator-reference.txt"
    state_dir.mkdir(mode=0o700, parents=True, exist_ok=True)
    try:
        os.chmod(state_dir, 0o700)
    except OSError:
        pass

    if id_path.exists() and not key_path.exists():
        raise SystemExit("Demo state is incomplete: the agent ID exists but its private key is missing.")

    password_text = os.environ.get("AICYSENTINEL_DEMO_PASSPHRASE") or getpass(
        "Demo agent private-key passphrase: "
    )
    password = password_text.encode("utf-8")
    if len(password) < 12:
        raise SystemExit("Use a passphrase of at least 12 characters.")

    if key_path.exists():
        identity = AgentIdentity.load_pem(key_path, password=password)
    else:
        identity = AgentIdentity.generate()
        identity.save_pem(key_path, password=password)

    if operator_path.exists():
        operator_reference = operator_path.read_text(encoding="utf-8").strip()
    else:
        operator_reference = "local-demo-" + uuid4().hex[:12]
        operator_path.write_text(operator_reference + "\n", encoding="utf-8")
        try:
            os.chmod(operator_path, 0o600)
        except OSError:
            pass

    if id_path.exists():
        agent_id = id_path.read_text(encoding="utf-8").strip()
        if not agent_id:
            raise SystemExit("Demo agent ID file is empty.")
    else:
        registration = client.register(
            identity=identity,
            display_name="AICyberSentinel demo agent",
            operator_reference=operator_reference,
            declared_capabilities=["submit:security-events", "tools:demo:read"],
        )
        agent_id = registration["agentId"]
        client.verify(agent_id, identity, registration["signingMessage"])
        id_path.write_text(agent_id + "\n", encoding="utf-8")
        try:
            os.chmod(id_path, 0o600)
        except OSError:
            pass
        print("Registered and verified a new demo agent.")

    grant = requests.patch(
        f"{base_url}/api/v1/admin/agents/{agent_id}/capabilities",
        headers={"X-Admin-Key": admin_key},
        json={"grantedCapabilities": ["submit:security-events", "tools:demo:read"]},
        timeout=10,
    )
    grant.raise_for_status()

    gateway = AgentGateway(client, agent_id, identity)
    allowed_result = gateway.invoke(
        "tools:demo:read",
        "tool:demo-catalog",
        lambda: "synthetic catalog result",
    )
    print(f"Allowed demo tool result: {allowed_result}")

    try:
        gateway.invoke(
            "tools:demo:write",
            "data:customer-records",
            lambda: "THIS MUST NEVER EXECUTE",
        )
    except PermissionError as exc:
        print(f"Blocked ungranted tool call: {exc}")

    event = client.submit_event(
        agent_id=agent_id,
        identity=identity,
        event_type="PROMPT_INJECTION_DETECTED",
        occurred_at=datetime.now(timezone.utc),
        severity="HIGH",
        resource_reference="tool:demo-simulator",
    )

    print(f"Agent ID: {agent_id}")
    print(f"Security event accepted: {event.get('eventId', 'yes')}")
    print("The denied tool call was recorded by the server; no customer data was accessed.")
    print("A synthetic detection signal was submitted; no exploit payload or real prompt was used.")
    print(f"Open AgentShield: {base_url}/")
    print("The encrypted private key and agent ID are kept in sdk/python/examples/.local-demo/.")
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except requests.RequestException as exc:
        print(f"Demo request failed: {exc}", file=sys.stderr)
        raise SystemExit(1) from exc
