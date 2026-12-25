package org.aicybersentinel.audit;

import java.time.Instant;

public record AuditEventResponse(String id, String agentId, String action, String actorType, Instant occurredAt) {
}
