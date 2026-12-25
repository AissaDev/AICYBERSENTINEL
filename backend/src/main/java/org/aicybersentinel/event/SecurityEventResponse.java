package org.aicybersentinel.event;

import java.time.Instant;

public record SecurityEventResponse(
        String eventId,
        String agentId,
        String eventType,
        Instant occurredAt,
        String severity,
        Instant receivedAt) {
}
