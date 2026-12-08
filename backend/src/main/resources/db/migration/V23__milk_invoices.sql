CREATE TABLE milk_invoices (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    customer_id UUID,
    subtotal NUMERIC(14,2),
    tax NUMERIC(14,2),
    total NUMERIC(14,2),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_milk_invoices_tenant ON milk_invoices(tenant_id);
CREATE INDEX idx_milk_invoices_tenant_id ON milk_invoices(tenant_id, id);

ALTER TABLE milk_invoices ENABLE ROW LEVEL SECURITY;
ALTER TABLE milk_invoices FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_milk_invoices ON milk_invoices
    USING (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid)
    WITH CHECK (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE, DELETE ON milk_invoices TO herdpulse_app;
