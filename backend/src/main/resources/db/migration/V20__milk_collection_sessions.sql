CREATE TABLE milk_collection_sessions (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    period VARCHAR(20),
    shed_id UUID REFERENCES sheds(id),
    status VARCHAR(30),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_milk_collection_sessions_tenant ON milk_collection_sessions(tenant_id);
CREATE INDEX idx_milk_collection_sessions_tenant_id ON milk_collection_sessions(tenant_id, id);

ALTER TABLE milk_collection_sessions ENABLE ROW LEVEL SECURITY;
ALTER TABLE milk_collection_sessions FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_milk_collection_sessions ON milk_collection_sessions
    USING (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid)
    WITH CHECK (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE, DELETE ON milk_collection_sessions TO herdpulse_app;
