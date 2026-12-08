CREATE TABLE inventory_batches (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    inventory_item_id UUID REFERENCES inventory_items(id),
    supplier_id UUID,
    batch_number VARCHAR(100),
    purchase_price NUMERIC(14,2),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_inventory_batches_tenant ON inventory_batches(tenant_id);
CREATE INDEX idx_inventory_batches_tenant_id ON inventory_batches(tenant_id, id);

ALTER TABLE inventory_batches ENABLE ROW LEVEL SECURITY;
ALTER TABLE inventory_batches FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_inventory_batches ON inventory_batches
    USING (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid)
    WITH CHECK (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE, DELETE ON inventory_batches TO herdpulse_app;
