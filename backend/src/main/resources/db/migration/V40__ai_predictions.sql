CREATE TABLE ai_predictions (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    target_type VARCHAR(100),
    target_id UUID,
    model_id VARCHAR(100),
    model_version VARCHAR(50),
    prediction JSONB,
    confidence NUMERIC(5,4),
    explanation TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ai_predictions_tenant ON ai_predictions(tenant_id);
CREATE INDEX idx_ai_predictions_tenant_id ON ai_predictions(tenant_id, id);

ALTER TABLE ai_predictions ENABLE ROW LEVEL SECURITY;
ALTER TABLE ai_predictions FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_ai_predictions ON ai_predictions
    USING (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid)
    WITH CHECK (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE, DELETE ON ai_predictions TO herdpulse_app;
