CREATE TABLE feed_formulations (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    name VARCHAR(200),
    target_category VARCHAR(255),
    dry_matter NUMERIC(12,3),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_feed_formulations_tenant ON feed_formulations(tenant_id);
CREATE INDEX idx_feed_formulations_tenant_id ON feed_formulations(tenant_id, id);

ALTER TABLE feed_formulations ENABLE ROW LEVEL SECURITY;
ALTER TABLE feed_formulations FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_feed_formulations ON feed_formulations
    USING (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid)
    WITH CHECK (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE, DELETE ON feed_formulations TO herdpulse_app;
