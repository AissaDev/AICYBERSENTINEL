package org.aicybersentinel.policy;

import java.time.Instant;

public record AuthorizationResponse(String agentId, String capability, String decision,
                                    String reason, Instant evaluatedAt) {
}
