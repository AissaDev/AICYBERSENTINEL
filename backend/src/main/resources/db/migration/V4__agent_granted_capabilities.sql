ALTER TABLE agents
    ADD COLUMN granted_capabilities_json TEXT NOT NULL DEFAULT '[]';
