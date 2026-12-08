CREATE TABLE pregnancy_records (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    animal_id UUID REFERENCES animals(id),
    breeding_record_id UUID,
    status VARCHAR(30),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_pregnancy_records_tenant ON pregnancy_records(tenant_id);
CREATE INDEX idx_pregnancy_records_tenant_id ON pregnancy_records(tenant_id, id);

ALTER TABLE pregnancy_records ENABLE ROW LEVEL SECURITY;
ALTER TABLE pregnancy_records FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_pregnancy_records ON pregnancy_records
    USING (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid)
    WITH CHECK (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE, DELETE ON pregnancy_records TO herdpulse_app;
