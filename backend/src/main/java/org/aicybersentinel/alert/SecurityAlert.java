package org.aicybersentinel.alert;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "security_alerts")
public class SecurityAlert {
    @Id
    private String id;

    @Column(name = "agent_id", nullable = false, length = 36)
    private String agentId;

    @Column(name = "rule_id", nullable = false, length = 80)
    private String ruleId;

    @Column(nullable = false, length = 20)
    private String severity;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(name = "evidence_event_id", nullable = false, length = 36)
    private String evidenceEventId;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected SecurityAlert() {
    }

    public SecurityAlert(String id, String agentId, String ruleId, String severity,
                         String title, String description, String evidenceEventId,
                         String status, Instant createdAt) {
        this.id = id;
        this.agentId = agentId;
        this.ruleId = ruleId;
        this.severity = severity;
        this.title = title;
        this.description = description;
        this.evidenceEventId = evidenceEventId;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getAgentId() { return agentId; }
    public String getRuleId() { return ruleId; }
    public String getSeverity() { return severity; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getEvidenceEventId() { return evidenceEventId; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
