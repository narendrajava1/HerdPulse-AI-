CREATE TABLE meat_sales (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    animal_id UUID REFERENCES animals(id),
    sale_type VARCHAR(30),
    live_weight NUMERIC(12,3),
    dressed_weight NUMERIC(12,3),
    rate NUMERIC(14,2),
    total NUMERIC(14,2),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_meat_sales_tenant ON meat_sales(tenant_id);
CREATE INDEX idx_meat_sales_tenant_id ON meat_sales(tenant_id, id);

ALTER TABLE meat_sales ENABLE ROW LEVEL SECURITY;
ALTER TABLE meat_sales FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_meat_sales ON meat_sales
    USING (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid)
    WITH CHECK (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE, DELETE ON meat_sales TO herdpulse_app;
