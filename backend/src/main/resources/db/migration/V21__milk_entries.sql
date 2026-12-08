CREATE TABLE milk_entries (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    session_id UUID REFERENCES milk_collection_sessions(id),
    animal_id UUID REFERENCES animals(id),
    yield NUMERIC(12,3),
    unit VARCHAR(20),
    fat NUMERIC(5,2),
    snf NUMERIC(5,2),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_milk_entries_tenant ON milk_entries(tenant_id);
CREATE INDEX idx_milk_entries_tenant_id ON milk_entries(tenant_id, id);

ALTER TABLE milk_entries ENABLE ROW LEVEL SECURITY;
ALTER TABLE milk_entries FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_milk_entries ON milk_entries
    USING (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid)
    WITH CHECK (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE, DELETE ON milk_entries TO herdpulse_app;
