CREATE TABLE animal_lineage (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    animal_id UUID REFERENCES animals(id),
    sire_id UUID REFERENCES animals(id),
    dam_id UUID REFERENCES animals(id),
    relation_type VARCHAR(30),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_animal_lineage_tenant ON animal_lineage(tenant_id);
CREATE INDEX idx_animal_lineage_tenant_id ON animal_lineage(tenant_id, id);

ALTER TABLE animal_lineage ENABLE ROW LEVEL SECURITY;
ALTER TABLE animal_lineage FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_animal_lineage ON animal_lineage
    USING (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid)
    WITH CHECK (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE, DELETE ON animal_lineage TO herdpulse_app;
