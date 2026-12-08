CREATE TABLE breeding_records (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    animal_id UUID REFERENCES animals(id),
    event_type VARCHAR(30),
    sire_id UUID REFERENCES animals(id),
    status VARCHAR(30),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_breeding_records_tenant ON breeding_records(tenant_id);
CREATE INDEX idx_breeding_records_tenant_id ON breeding_records(tenant_id, id);

ALTER TABLE breeding_records ENABLE ROW LEVEL SECURITY;
ALTER TABLE breeding_records FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_breeding_records ON breeding_records
    USING (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid)
    WITH CHECK (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE, DELETE ON breeding_records TO herdpulse_app;
