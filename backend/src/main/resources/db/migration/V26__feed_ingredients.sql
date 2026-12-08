CREATE TABLE feed_ingredients (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    formulation_id UUID REFERENCES feed_formulations(id),
    inventory_item_id UUID,
    quantity NUMERIC(12,3),
    unit VARCHAR(20),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_feed_ingredients_tenant ON feed_ingredients(tenant_id);
CREATE INDEX idx_feed_ingredients_tenant_id ON feed_ingredients(tenant_id, id);

ALTER TABLE feed_ingredients ENABLE ROW LEVEL SECURITY;
ALTER TABLE feed_ingredients FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_feed_ingredients ON feed_ingredients
    USING (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid)
    WITH CHECK (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE, DELETE ON feed_ingredients TO herdpulse_app;
