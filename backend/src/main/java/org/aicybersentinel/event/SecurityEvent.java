package org.aicybersentinel.event;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "security_events")
public class SecurityEvent {
    @Id
    private String id;

    @Column(name = "agent_id", nullable = false, length = 36)
    private String agentId;

    @Column(name = "event_type", nullable = false, length = 80)
    private String eventType;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(nullable = false, length = 20)
    private String severity;

    @Column(name = "resource_reference", length = 200)
    private String resourceReference;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    protected SecurityEvent() {
    }

    public SecurityEvent(String id, String agentId, String eventType, Instant occurredAt,
                         String severity, String resourceReference, Instant receivedAt) {
        this.id = id;
        this.agentId = agentId;
        this.eventType = eventType;
        this.occurredAt = occurredAt;
        this.severity = severity;
        this.resourceReference = resourceReference;
        this.receivedAt = receivedAt;
    }

    public String getId() { return id; }
    public String getAgentId() { return agentId; }
    public String getEventType() { return eventType; }
    public Instant getOccurredAt() { return occurredAt; }
    public String getSeverity() { return severity; }
    public String getResourceReference() { return resourceReference; }
    public Instant getReceivedAt() { return receivedAt; }
}
