CREATE TABLE milk_deliveries (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    customer_id UUID,
    session_id UUID REFERENCES milk_collection_sessions(id),
    quantity NUMERIC(12,3),
    unit VARCHAR(20),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_milk_deliveries_tenant ON milk_deliveries(tenant_id);
CREATE INDEX idx_milk_deliveries_tenant_id ON milk_deliveries(tenant_id, id);

ALTER TABLE milk_deliveries ENABLE ROW LEVEL SECURITY;
ALTER TABLE milk_deliveries FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_milk_deliveries ON milk_deliveries
    USING (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid)
    WITH CHECK (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE, DELETE ON milk_deliveries TO herdpulse_app;
