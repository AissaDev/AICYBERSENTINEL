CREATE TABLE agents (
    id VARCHAR(36) PRIMARY KEY,
    display_name VARCHAR(120) NOT NULL,
    operator_reference VARCHAR(160) NOT NULL,
    public_key_base64 VARCHAR(512) NOT NULL,
    capabilities_json TEXT NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE agent_challenges (
    id VARCHAR(36) PRIMARY KEY,
    agent_id VARCHAR(36) NOT NULL REFERENCES agents(id),
    nonce VARCHAR(128) NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    consumed BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE INDEX idx_agent_challenges_agent ON agent_challenges(agent_id);

CREATE TABLE request_nonces (
    id VARCHAR(36) PRIMARY KEY,
    agent_id VARCHAR(36) NOT NULL REFERENCES agents(id),
    nonce VARCHAR(128) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_request_nonce_agent_nonce UNIQUE(agent_id, nonce)
);

CREATE TABLE security_events (
    id VARCHAR(36) PRIMARY KEY,
    agent_id VARCHAR(36) NOT NULL REFERENCES agents(id),
    event_type VARCHAR(80) NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    severity VARCHAR(20) NOT NULL,
    resource_reference VARCHAR(200),
    received_at TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_security_events_agent_time ON security_events(agent_id, received_at);
