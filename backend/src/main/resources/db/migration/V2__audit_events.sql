CREATE TABLE audit_events (
    id VARCHAR(36) PRIMARY KEY,
    agent_id VARCHAR(36) NOT NULL REFERENCES agents(id),
    action VARCHAR(80) NOT NULL,
    actor_type VARCHAR(40) NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_audit_events_agent_time ON audit_events(agent_id, occurred_at);
