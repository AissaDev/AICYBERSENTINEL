package org.aicybersentinel.agent;

import jakarta.validation.constraints.NotNull;

public record ChangeAgentStatusRequest(@NotNull AgentStatus status) {
}
