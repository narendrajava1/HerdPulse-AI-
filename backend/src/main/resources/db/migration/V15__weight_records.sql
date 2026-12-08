CREATE TABLE weight_records (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    animal_id UUID REFERENCES animals(id),
    weight NUMERIC(12,3),
    unit VARCHAR(20),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_weight_records_tenant ON weight_records(tenant_id);
CREATE INDEX idx_weight_records_tenant_id ON weight_records(tenant_id, id);

ALTER TABLE weight_records ENABLE ROW LEVEL SECURITY;
ALTER TABLE weight_records FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_weight_records ON weight_records
    USING (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid)
    WITH CHECK (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE, DELETE ON weight_records TO herdpulse_app;
