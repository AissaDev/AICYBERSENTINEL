package org.aicybersentinel.event;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

@Entity
@Table(name = "request_nonces", uniqueConstraints = @UniqueConstraint(
        name = "uq_request_nonce_agent_nonce", columnNames = {"agent_id", "nonce"}))
public class RequestNonce {
    @Id
    private String id;

    @Column(name = "agent_id", nullable = false, length = 36)
    private String agentId;

    @Column(nullable = false, length = 128)
    private String nonce;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected RequestNonce() {
    }

    public RequestNonce(String id, String agentId, String nonce, Instant createdAt) {
        this.id = id;
        this.agentId = agentId;
        this.nonce = nonce;
        this.createdAt = createdAt;
    }
}
