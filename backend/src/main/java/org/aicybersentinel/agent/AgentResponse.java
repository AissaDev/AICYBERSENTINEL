package org.aicybersentinel.agent;

import java.time.Instant;
import java.util.List;

public record AgentResponse(
        String id,
        String displayName,
        String operatorReference,
        List<String> capabilities,
        AgentStatus status,
        Instant createdAt) {
}
