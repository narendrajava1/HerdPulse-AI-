CREATE TABLE sync_events (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    device_id VARCHAR(255),
    user_id UUID REFERENCES users(id),
    client_uuid VARCHAR(255),
    operation_type VARCHAR(30),
    status VARCHAR(30),
    conflict_version BIGINT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_sync_events_tenant ON sync_events(tenant_id);
CREATE INDEX idx_sync_events_tenant_id ON sync_events(tenant_id, id);

ALTER TABLE sync_events ENABLE ROW LEVEL SECURITY;
ALTER TABLE sync_events FORCE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation_sync_events ON sync_events
    USING (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid)
    WITH CHECK (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid);

GRANT SELECT, INSERT, UPDATE, DELETE ON sync_events TO herdpulse_app;
