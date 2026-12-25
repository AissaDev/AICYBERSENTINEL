package org.aicybersentinel.agent;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "agents")
public class Agent {
    @Id
    private String id;

    @Column(name = "display_name", nullable = false, length = 120)
    private String displayName;

    @Column(name = "operator_reference", nullable = false, length = 160)
    private String operatorReference;

    @Column(name = "public_key_base64", nullable = false, length = 512)
    private String publicKeyBase64;

    @Column(name = "capabilities_json", nullable = false, columnDefinition = "text")
    private String capabilitiesJson;

    @Column(name = "granted_capabilities_json", nullable = false, columnDefinition = "text")
    private String grantedCapabilitiesJson;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AgentStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Agent() {
    }

    public Agent(String id, String displayName, String operatorReference,
                 String publicKeyBase64, String capabilitiesJson, Instant createdAt) {
        this.id = id;
        this.displayName = displayName;
        this.operatorReference = operatorReference;
        this.publicKeyBase64 = publicKeyBase64;
        this.capabilitiesJson = capabilitiesJson;
        this.grantedCapabilitiesJson = "[]";
        this.status = AgentStatus.PENDING;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public String getOperatorReference() { return operatorReference; }
    public String getPublicKeyBase64() { return publicKeyBase64; }
    public String getCapabilitiesJson() { return capabilitiesJson; }
    public String getGrantedCapabilitiesJson() { return grantedCapabilitiesJson; }
    public void setGrantedCapabilitiesJson(String grantedCapabilitiesJson) { this.grantedCapabilitiesJson = grantedCapabilitiesJson; }
    public AgentStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public void activate() { this.status = AgentStatus.ACTIVE; }
    public void setStatus(AgentStatus status) { this.status = status; }
}
