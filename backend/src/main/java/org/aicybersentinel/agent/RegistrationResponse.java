package org.aicybersentinel.agent;

import java.time.Instant;

public record RegistrationResponse(
        String agentId,
        AgentStatus status,
        String challenge,
        Instant expiresAt,
        String signingMessage) {
}
