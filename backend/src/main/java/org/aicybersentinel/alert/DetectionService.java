package org.aicybersentinel.alert;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.aicybersentinel.event.SecurityEvent;
import org.aicybersentinel.event.SecurityEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DetectionService {
    private static final Set<String> SUSPICIOUS_EVENT_TYPES = Set.of(
            "PROMPT_INJECTION_DETECTED",
            "DATA_EXFILTRATION_SUSPECTED",
            "UNAUTHORIZED_TOOL_CALL",
            "AGENT_POLICY_VIOLATION");
    private static final Set<String> REPEATED_DENIAL_TYPES = Set.of("AUTH_FAILURE", "TOOL_ACCESS_DENIED");
    private static final long ALERT_COOLDOWN_MINUTES = 5;

    private final SecurityAlertRepository alerts;
    private final SecurityEventRepository events;

    public DetectionService(SecurityAlertRepository alerts, SecurityEventRepository events) {
        this.alerts = alerts;
        this.events = events;
    }

    @Transactional
    public void evaluate(SecurityEvent event) {
        if ("HIGH".equals(event.getSeverity()) || "CRITICAL".equals(event.getSeverity())) {
            createIfOutsideCooldown(event, "HIGH_SEVERITY_EVENT", event.getSeverity(),
                    "High-severity security signal reported",
                    "An active agent reported event type " + event.getEventType() + ".");
        }

        if (SUSPICIOUS_EVENT_TYPES.contains(event.getEventType())) {
            createIfOutsideCooldown(event, "SUSPICIOUS_AGENT_SIGNAL", "HIGH",
                    "Suspicious agent activity signal",
                    "An agent reported a signal matching rule " + event.getEventType() + ".");
        }

        if (REPEATED_DENIAL_TYPES.contains(event.getEventType())) {
            long count = events.countByAgentIdAndEventTypeAndReceivedAtAfter(
                    event.getAgentId(), event.getEventType(), Instant.now().minusSeconds(300));
            if (count >= 5) {
                createIfOutsideCooldown(event, "REPEATED_ACCESS_DENIALS", "HIGH",
                        "Repeated access denials",
                        "At least five " + event.getEventType() + " events were received from this agent in five minutes.");
            }
        }
    }

    @Transactional(readOnly = true)
    public List<SecurityAlertResponse> findForAgent(String agentId) {
        return mapAlerts(alerts.findTop100ByAgentIdOrderByCreatedAtDesc(agentId));
    }

    @Transactional(readOnly = true)
    public List<SecurityAlertResponse> findRecent() {
        return mapAlerts(alerts.findTop100ByOrderByCreatedAtDesc());
    }

    private List<SecurityAlertResponse> mapAlerts(List<SecurityAlert> records) {
        return records.stream()
                .map(alert -> new SecurityAlertResponse(alert.getId(), alert.getAgentId(),
                        alert.getRuleId(), alert.getSeverity(), alert.getTitle(), alert.getDescription(),
                        alert.getEvidenceEventId(), alert.getStatus(), alert.getCreatedAt()))
                .toList();
    }

    private void createIfOutsideCooldown(SecurityEvent event, String ruleId, String severity,
                                          String title, String description) {
        Instant cutoff = Instant.now().minusSeconds(ALERT_COOLDOWN_MINUTES * 60);
        if (!alerts.existsByAgentIdAndRuleIdAndCreatedAtAfter(event.getAgentId(), ruleId, cutoff)) {
            alerts.save(new SecurityAlert(UUID.randomUUID().toString(), event.getAgentId(), ruleId,
                    severity, title, description, event.getId(), "OPEN", Instant.now()));
        }
    }
}
