CREATE TABLE audit_log_archives (
    id UUID NOT NULL,
    PRIMARY KEY (id, occurred_at),
    tenant_id UUID NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    occurred_at TIMESTAMPTZ NOT NULL,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id UUID,
    archive_payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
) PARTITION BY RANGE (occurred_at);

CREATE TABLE audit_log_archives_default PARTITION OF audit_log_archives DEFAULT;

CREATE INDEX idx_audit_log_archives_tenant_time ON audit_log_archives(tenant_id, occurred_at);
ALTER TABLE audit_log_archives ENABLE ROW LEVEL SECURITY;
ALTER TABLE audit_log_archives FORCE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation_audit_log_archives ON audit_log_archives
    USING (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid)
    WITH CHECK (tenant_id = NULLIF(current_setting('app.tenant_id', true), '')::uuid);
GRANT SELECT, INSERT, UPDATE, DELETE ON audit_log_archives TO herdpulse_app;
