package org.aicybersentinel.agent;

import java.util.List;

public record AgentCapabilitiesResponse(String agentId, List<String> grantedCapabilities) {
}
