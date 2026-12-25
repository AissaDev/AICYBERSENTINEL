package org.aicybersentinel.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "audit_events")
public class AuditEvent {
    @Id
    private String id;

    @Column(name = "agent_id", nullable = false, length = 36)
    private String agentId;

    @Column(nullable = false, length = 80)
    private String action;

    @Column(name = "actor_type", nullable = false, length = 40)
    private String actorType;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected AuditEvent() {
    }

    public AuditEvent(String id, String agentId, String action, String actorType, Instant occurredAt) {
        this.id = id;
        this.agentId = agentId;
        this.action = action;
        this.actorType = actorType;
        this.occurredAt = occurredAt;
    }

    public String getId() { return id; }
    public String getAgentId() { return agentId; }
    public String getAction() { return action; }
    public String getActorType() { return actorType; }
    public Instant getOccurredAt() { return occurredAt; }
}
