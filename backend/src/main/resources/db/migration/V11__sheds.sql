CREATE TABLE sheds (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    name VARCHAR(200),
    code VARCHAR(50),
    status VARCHAR(30),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_sheds_tenant ON sheds(tenant_id);
CREATE INDEX idx_sheds_tenant_id ON sheds(tenant_id, id);

ALTER TABLE sheds ENABLE ROW LEVEL SECURITY;
ALTER TABLE sheds FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_sheds ON sheds
    USING (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid)
    WITH CHECK (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE, DELETE ON sheds TO herdpulse_app;
