package org.aicybersentinel.agent;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "agent_challenges")
public class AgentChallenge {
    @Id
    private String id;

    @Column(name = "agent_id", nullable = false, length = 36)
    private String agentId;

    @Column(nullable = false, length = 128)
    private String nonce;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private boolean consumed;

    protected AgentChallenge() {
    }

    public AgentChallenge(String id, String agentId, String nonce, Instant expiresAt) {
        this.id = id;
        this.agentId = agentId;
        this.nonce = nonce;
        this.expiresAt = expiresAt;
        this.consumed = false;
    }

    public String getId() { return id; }
    public String getAgentId() { return agentId; }
    public String getNonce() { return nonce; }
    public Instant getExpiresAt() { return expiresAt; }
    public boolean isConsumed() { return consumed; }
    public void consume() { this.consumed = true; }
}
