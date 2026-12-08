CREATE TABLE unit_conversions (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    from_unit_id UUID REFERENCES inventory_units(id),
    to_unit_id UUID REFERENCES inventory_units(id),
    factor NUMERIC(18,8),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_unit_conversions_tenant ON unit_conversions(tenant_id);
CREATE INDEX idx_unit_conversions_tenant_id ON unit_conversions(tenant_id, id);

ALTER TABLE unit_conversions ENABLE ROW LEVEL SECURITY;
ALTER TABLE unit_conversions FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_unit_conversions ON unit_conversions
    USING (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid)
    WITH CHECK (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE, DELETE ON unit_conversions TO herdpulse_app;
