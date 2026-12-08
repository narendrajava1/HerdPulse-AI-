CREATE TABLE animal_batches (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    shed_id UUID REFERENCES sheds(id),
    species VARCHAR(100),
    name VARCHAR(200),
    status VARCHAR(30),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_animal_batches_tenant ON animal_batches(tenant_id);
CREATE INDEX idx_animal_batches_tenant_id ON animal_batches(tenant_id, id);

ALTER TABLE animal_batches ENABLE ROW LEVEL SECURITY;
ALTER TABLE animal_batches FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_animal_batches ON animal_batches
    USING (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid)
    WITH CHECK (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE, DELETE ON animal_batches TO herdpulse_app;
