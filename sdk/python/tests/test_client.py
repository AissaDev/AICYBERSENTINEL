import base64
import hashlib
import json
from datetime import datetime

import pytest
from cryptography.hazmat.primitives import serialization
from aicybersentinel import AgentClient, AgentIdentity


class FakeResponse:
    def __init__(self, payload):
        self.payload = payload

    def raise_for_status(self):
        return None

    def json(self):
        return self.payload


class FakeSession:
    def __init__(self, *responses):
        self.responses = list(responses)
        self.calls = []

    def post(self, url, **kwargs):
        self.calls.append((url, kwargs))
        return self.responses.pop(0)


def public_key(identity):
    return serialization.load_der_public_key(base64.b64decode(identity.public_key_base64))


def test_register_sends_public_key_and_declared_capabilities():
    identity = AgentIdentity.generate()
    session = FakeSession(FakeResponse({"agentId": "agent-123", "status": "PENDING"}))
    client = AgentClient("https://registry.example/", session=session)

    result = client.register(identity, "Inventory agent", "org-inventory", ["read:inventory"])

    assert result["agentId"] == "agent-123"
    url, request = session.calls[0]
    assert url == "https://registry.example/api/v1/agents"
    assert request["json"]["publicKeyBase64"] == identity.public_key_base64
    assert request["json"]["capabilities"] == ["read:inventory"]


def test_verify_signs_exact_server_challenge():
    identity = AgentIdentity.generate()
    session = FakeSession(FakeResponse({"status": "ACTIVE"}))
    client = AgentClient("http://localhost:8080", session=session)
    message = "AICyberSentinel-Agent-Proof-v1\nagent-123\nnonce\n1770000000000"

    result = client.verify("agent-123", identity, message)

    assert result["status"] == "ACTIVE"
    signature = base64.b64decode(session.calls[0][1]["json"]["signatureBase64"])
    public_key(identity).verify(signature, message.encode("utf-8"))


def test_event_signature_covers_exact_raw_json_body():
    identity = AgentIdentity.generate()
    session = FakeSession(FakeResponse({"eventId": "event-123"}))
    client = AgentClient("http://localhost:8080", session=session)

    result = client.submit_event(
        agent_id="agent-123",
        identity=identity,
        event_type="TOOL_ACCESS_DENIED",
        occurred_at="2026-12-25T10:00:00Z",
        severity="HIGH",
        resource_reference="tool:inventory-export",
    )

    assert result["eventId"] == "event-123"
    url, request = session.calls[0]
    assert url == "http://localhost:8080/api/v1/events"
    body = request["data"]
    payload = json.loads(body)
    assert payload["eventType"] == "TOOL_ACCESS_DENIED"
    assert "prompt" not in body.decode("utf-8").lower()

    headers = request["headers"]
    digest = hashlib.sha256(body).hexdigest()
    canonical = "\n".join([
        "AICyberSentinel-Request-v1",
        "agent-123",
        headers["X-Agent-Timestamp"],
        headers["X-Agent-Nonce"],
        "POST",
        "/api/v1/events",
        digest,
    ])
    signature = base64.b64decode(headers["X-Agent-Signature"])
    public_key(identity).verify(signature, canonical.encode("utf-8"))
    assert 16 <= len(headers["X-Agent-Nonce"]) <= 128


def test_naive_datetime_is_rejected():
    identity = AgentIdentity.generate()
    client = AgentClient("http://localhost:8080", session=FakeSession())

    with pytest.raises(ValueError, match="timezone"):
        client.submit_event(
            "agent-123",
            identity,
            "TOOL_ACCESS_DENIED",
            datetime(2026, 12, 25, 10, 0, 0),
            "HIGH",
        )

def test_encrypted_private_key_round_trip(tmp_path):
    identity = AgentIdentity.generate()
    path = tmp_path / "agent.pem"
    password = b"test-only-password"

    identity.save_pem(path, password=password)
    restored = AgentIdentity.load_pem(path, password=password)

    assert restored.public_key_base64 == identity.public_key_base64


def test_authorize_signature_covers_exact_body_and_path():
    identity = AgentIdentity.generate()
    session = FakeSession(FakeResponse({
        "agentId": "agent-123",
        "capability": "tools:demo:read",
        "decision": "ALLOW",
        "reason": "CAPABILITY_GRANTED",
    }))
    client = AgentClient("http://localhost:8080", session=session)

    result = client.authorize(
        "agent-123",
        identity,
        "tools:demo:read",
        "tool:demo-catalog",
    )

    assert result["decision"] == "ALLOW"
    url, request = session.calls[0]
    path = "/api/v1/agents/agent-123/authorize"
    assert url == "http://localhost:8080" + path
    body = request["data"]
    assert json.loads(body) == {
        "capability": "tools:demo:read",
        "resourceReference": "tool:demo-catalog",
    }
    headers = request["headers"]
    canonical = "\n".join([
        "AICyberSentinel-Request-v1",
        "agent-123",
        headers["X-Agent-Timestamp"],
        headers["X-Agent-Nonce"],
        "POST",
        path,
        hashlib.sha256(body).hexdigest(),
    ])
    signature = base64.b64decode(headers["X-Agent-Signature"])
    public_key(identity).verify(signature, canonical.encode("utf-8"))


def test_gateway_invokes_tool_only_when_policy_allows():
    from aicybersentinel import AgentGateway

    class AllowClient:
        def authorize(self, *args, **kwargs):
            return {"agentId": "agent-123", "capability": "tools:demo:read",
                    "decision": "ALLOW", "reason": "CAPABILITY_GRANTED"}

    calls = []
    gateway = AgentGateway(AllowClient(), "agent-123", AgentIdentity.generate())

    result = gateway.invoke(
        "tools:demo:read",
        "tool:demo-catalog",
        lambda value: calls.append(value) or "result",
        "called",
    )

    assert result == "result"
    assert calls == ["called"]


def test_gateway_rejects_mismatched_policy_response():
    from aicybersentinel import AgentGateway

    class MismatchedClient:
        def authorize(self, *args, **kwargs):
            return {
                "agentId": "another-agent",
                "capability": "tools:demo:read",
                "decision": "ALLOW",
                "reason": "CAPABILITY_GRANTED",
            }

    calls = []
    gateway = AgentGateway(MismatchedClient(), "agent-123", AgentIdentity.generate())

    with pytest.raises(PermissionError, match="POLICY_RESPONSE_MISMATCH"):
        gateway.invoke(
            "tools:demo:read",
            "tool:demo-catalog",
            lambda: calls.append("must-not-run"),
        )

    assert calls == []


def test_gateway_never_invokes_tool_when_policy_denies():
    from aicybersentinel import AgentGateway

    class DenyClient:
        def authorize(self, *args, **kwargs):
            return {"agentId": "agent-123", "capability": "tools:demo:write",
                    "decision": "DENY", "reason": "CAPABILITY_NOT_GRANTED"}

    calls = []
    gateway = AgentGateway(DenyClient(), "agent-123", AgentIdentity.generate())

    with pytest.raises(PermissionError, match="CAPABILITY_NOT_GRANTED"):
        gateway.invoke(
            "tools:demo:write",
            "data:customer-records",
            lambda: calls.append("must-not-run"),
        )

    assert calls == []
