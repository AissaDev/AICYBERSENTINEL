from __future__ import annotations

import base64
import hashlib
import json
import os
import time
from datetime import datetime
from pathlib import Path
from typing import Any, Callable

import requests
from cryptography.hazmat.primitives import serialization
from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PrivateKey


class AgentIdentity:
    """An Ed25519 identity whose private key stays with the agent operator."""

    def __init__(self, private_key: Ed25519PrivateKey) -> None:
        self._private_key = private_key

    @classmethod
    def generate(cls) -> "AgentIdentity":
        return cls(Ed25519PrivateKey.generate())

    @classmethod
    def load_pem(cls, path: str | Path, password: bytes) -> "AgentIdentity":
        key = serialization.load_pem_private_key(Path(path).read_bytes(), password=password)
        if not isinstance(key, Ed25519PrivateKey):
            raise ValueError("The key file must contain an Ed25519 private key")
        return cls(key)

    def save_pem(self, path: str | Path, password: bytes) -> None:
        destination = Path(path)
        destination.parent.mkdir(parents=True, exist_ok=True)
        pem = self._private_key.private_bytes(
            encoding=serialization.Encoding.PEM,
            format=serialization.PrivateFormat.PKCS8,
            encryption_algorithm=serialization.BestAvailableEncryption(password),
        )
        destination.write_bytes(pem)
        try:
            os.chmod(destination, 0o600)
        except OSError:
            # File permission semantics vary across operating systems.
            pass

    @property
    def public_key_base64(self) -> str:
        encoded = self._private_key.public_key().public_bytes(
            encoding=serialization.Encoding.DER,
            format=serialization.PublicFormat.SubjectPublicKeyInfo,
        )
        return base64.b64encode(encoded).decode("ascii")

    def sign(self, message: bytes) -> str:
        return base64.b64encode(self._private_key.sign(message)).decode("ascii")


class AgentClient:
    """Small HTTP client implementing the v0.1 registration and event contract."""

    def __init__(
        self,
        base_url: str,
        timeout: float = 10.0,
        session: requests.Session | None = None,
    ) -> None:
        self.base_url = base_url.rstrip("/")
        self.timeout = timeout
        self.session = session or requests.Session()

    def register(
        self,
        identity: AgentIdentity,
        display_name: str,
        operator_reference: str,
        declared_capabilities: list[str],
    ) -> dict[str, Any]:
        response = self.session.post(
            f"{self.base_url}/api/v1/agents",
            json={
                "displayName": display_name,
                "operatorReference": operator_reference,
                "publicKeyBase64": identity.public_key_base64,
                "capabilities": declared_capabilities,
            },
            timeout=self.timeout,
        )
        response.raise_for_status()
        return response.json()

    def verify(self, agent_id: str, identity: AgentIdentity, signing_message: str) -> dict[str, Any]:
        response = self.session.post(
            f"{self.base_url}/api/v1/agents/{agent_id}/verify",
            json={"signatureBase64": identity.sign(signing_message.encode("utf-8"))},
            timeout=self.timeout,
        )
        response.raise_for_status()
        return response.json()

    def authorize(
        self,
        agent_id: str,
        identity: AgentIdentity,
        capability: str,
        resource_reference: str | None = None,
    ) -> dict[str, Any]:
        payload: dict[str, Any] = {"capability": capability}
        if resource_reference is not None:
            payload["resourceReference"] = resource_reference

        raw_body = json.dumps(payload, separators=(",", ":"), ensure_ascii=False).encode("utf-8")
        timestamp = str(int(time.time() * 1000))
        nonce = base64.urlsafe_b64encode(os.urandom(24)).decode("ascii").rstrip("=")
        path = f"/api/v1/agents/{agent_id}/authorize"
        body_digest = hashlib.sha256(raw_body).hexdigest()
        canonical = "\n".join(
            [
                "AICyberSentinel-Request-v1",
                agent_id,
                timestamp,
                nonce,
                "POST",
                path,
                body_digest,
            ]
        )
        signature = identity.sign(canonical.encode("utf-8"))
        response = self.session.post(
            f"{self.base_url}{path}",
            data=raw_body,
            headers={
                "Content-Type": "application/json",
                "X-Agent-Timestamp": timestamp,
                "X-Agent-Nonce": nonce,
                "X-Agent-Signature": signature,
            },
            timeout=self.timeout,
        )
        response.raise_for_status()
        return response.json()

    def submit_event(
        self,
        agent_id: str,
        identity: AgentIdentity,
        event_type: str,
        occurred_at: datetime | str,
        severity: str,
        resource_reference: str | None = None,
    ) -> dict[str, Any]:
        if isinstance(occurred_at, datetime):
            if occurred_at.tzinfo is None:
                raise ValueError("occurred_at must include a timezone")
            occurred_at_value = occurred_at.isoformat()
        else:
            occurred_at_value = occurred_at

        payload: dict[str, Any] = {
            "eventType": event_type,
            "occurredAt": occurred_at_value,
            "severity": severity,
        }
        if resource_reference is not None:
            payload["resourceReference"] = resource_reference

        raw_body = json.dumps(payload, separators=(",", ":"), ensure_ascii=False).encode("utf-8")
        timestamp = str(int(time.time() * 1000))
        nonce = base64.urlsafe_b64encode(os.urandom(24)).decode("ascii").rstrip("=")
        body_digest = hashlib.sha256(raw_body).hexdigest()
        canonical = "\n".join(
            [
                "AICyberSentinel-Request-v1",
                agent_id,
                timestamp,
                nonce,
                "POST",
                "/api/v1/events",
                body_digest,
            ]
        )
        signature = identity.sign(canonical.encode("utf-8"))

        response = self.session.post(
            f"{self.base_url}/api/v1/events",
            data=raw_body,
            headers={
                "Content-Type": "application/json",
                "X-Agent-Id": agent_id,
                "X-Agent-Timestamp": timestamp,
                "X-Agent-Nonce": nonce,
                "X-Agent-Signature": signature,
            },
            timeout=self.timeout,
        )
        response.raise_for_status()
        return response.json()


class AgentGateway:
    """Reference SDK wrapper that checks policy before invoking a local tool."""

    def __init__(self, client: AgentClient, agent_id: str, identity: AgentIdentity) -> None:
        self.client = client
        self.agent_id = agent_id
        self.identity = identity

    def invoke(
        self,
        capability: str,
        resource_reference: str | None,
        tool: Callable[..., Any],
        *args: Any,
        **kwargs: Any,
    ) -> Any:
        if not callable(tool):
            raise TypeError("tool must be callable")
        decision = self.client.authorize(
            self.agent_id,
            self.identity,
            capability,
            resource_reference,
        )
        if decision.get("agentId") != self.agent_id or decision.get("capability") != capability:
            raise PermissionError("Tool invocation denied: POLICY_RESPONSE_MISMATCH")
        if decision.get("decision") != "ALLOW":
            reason = decision.get("reason", "POLICY_DENIED")
            raise PermissionError(f"Tool invocation denied: {reason}")
        return tool(*args, **kwargs)
