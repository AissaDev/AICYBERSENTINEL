package org.aicybersentinel.policy;

import java.time.Instant;
import java.util.UUID;
import org.aicybersentinel.agent.Agent;
import org.aicybersentinel.agent.AgentService;
import org.aicybersentinel.audit.AuditService;
import org.aicybersentinel.alert.DetectionService;
import org.aicybersentinel.event.SecurityEvent;
import org.aicybersentinel.event.SecurityEventRepository;
import org.aicybersentinel.security.AgentRequestAuthenticator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AgentAuthorizationService {
    private final AgentRequestAuthenticator authenticator;
    private final AgentService agentService;
    private final SecurityEventRepository events;
    private final DetectionService detectionService;
    private final AuditService auditService;

    public AgentAuthorizationService(AgentRequestAuthenticator authenticator, AgentService agentService,
                                     SecurityEventRepository events, DetectionService detectionService,
                                     AuditService auditService) {
        this.authenticator = authenticator;
        this.agentService = agentService;
        this.events = events;
        this.detectionService = detectionService;
        this.auditService = auditService;
    }

    @Transactional
    public AuthorizationResponse authorize(String agentId, String timestamp, String nonce, String signature,
                                           String rawBody, AuthorizeToolRequest request) {
        String path = "/api/v1/agents/" + agentId + "/authorize";
        Agent agent = authenticator.authenticate(agentId, timestamp, nonce, signature,
                "POST", path, rawBody);
        Instant evaluatedAt = Instant.now();

        if (!agentService.hasGrantedCapability(agent, request.capability())) {
            SecurityEvent denied = events.save(new SecurityEvent(UUID.randomUUID().toString(), agentId,
                    "TOOL_ACCESS_DENIED", evaluatedAt, "WARN", request.resourceReference(), evaluatedAt));
            detectionService.evaluate(denied);
            auditService.record(agentId, "TOOL_ACCESS_DENIED", "GATEWAY");
            return new AuthorizationResponse(agentId, request.capability(),
                    "DENY", "CAPABILITY_NOT_GRANTED", evaluatedAt);
        }

        return new AuthorizationResponse(agentId, request.capability(),
                "ALLOW", "CAPABILITY_GRANTED", evaluatedAt);
    }
}
