package org.aicybersentinel.alert;

import java.time.Instant;

public record SecurityAlertResponse(
        String id,
        String agentId,
        String ruleId,
        String severity,
        String title,
        String description,
        String evidenceEventId,
        String status,
        Instant createdAt) {
}
