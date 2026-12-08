CREATE TABLE feed_distribution (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    formulation_id UUID REFERENCES feed_formulations(id),
    shed_id UUID REFERENCES sheds(id),
    batch_id UUID REFERENCES animal_batches(id),
    quantity NUMERIC(12,3),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_feed_distribution_tenant ON feed_distribution(tenant_id);
CREATE INDEX idx_feed_distribution_tenant_id ON feed_distribution(tenant_id, id);

ALTER TABLE feed_distribution ENABLE ROW LEVEL SECURITY;
ALTER TABLE feed_distribution FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_feed_distribution ON feed_distribution
    USING (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid)
    WITH CHECK (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE, DELETE ON feed_distribution TO herdpulse_app;
