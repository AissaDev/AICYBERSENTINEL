package org.aicybersentinel.event;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.aicybersentinel.agent.Agent;
import org.aicybersentinel.alert.DetectionService;
import org.aicybersentinel.agent.AgentService;
import org.aicybersentinel.common.ApiException;
import org.aicybersentinel.security.AgentRequestAuthenticator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SecurityEventService {
    private static final String EVENT_PATH = "/api/v1/events";
    private final AgentService agentService;
    private final AgentRequestAuthenticator authenticator;
    private final SecurityEventRepository events;
    private final DetectionService detectionService;

    public SecurityEventService(AgentService agentService, AgentRequestAuthenticator authenticator,
                                SecurityEventRepository events, DetectionService detectionService) {
        this.agentService = agentService;
        this.authenticator = authenticator;
        this.events = events;
        this.detectionService = detectionService;
    }

    @Transactional
    public SecurityEventResponse accept(String agentId, String timestampHeader, String nonce,
                                        String signatureBase64, String rawBody,
                                        SubmitSecurityEventRequest request) {
        Agent agent = authenticator.authenticate(agentId, timestampHeader, nonce, signatureBase64,
                "POST", EVENT_PATH, rawBody);
        agentService.requireActiveAgentWithCapability(agent, "submit:security-events");
        if (request.occurredAt().isAfter(Instant.now().plusSeconds(300))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Event timestamp is in the future");
        }

        Instant receivedAt = Instant.now();
        SecurityEvent event = events.save(new SecurityEvent(UUID.randomUUID().toString(), agentId,
                request.eventType(), request.occurredAt(), request.severity(),
                request.resourceReference(), receivedAt));
        detectionService.evaluate(event);
        return new SecurityEventResponse(event.getId(), event.getAgentId(), event.getEventType(),
                event.getOccurredAt(), event.getSeverity(), event.getReceivedAt());
    }

    @Transactional(readOnly = true)
    public List<SecurityEventResponse> findForAgent(String agentId) {
        agentService.get(agentId);
        return events.findTop100ByAgentIdOrderByReceivedAtDesc(agentId).stream()
                .map(event -> new SecurityEventResponse(event.getId(), event.getAgentId(),
                        event.getEventType(), event.getOccurredAt(), event.getSeverity(), event.getReceivedAt()))
                .toList();
    }
}
