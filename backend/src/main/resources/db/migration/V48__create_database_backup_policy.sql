CREATE TABLE database_backup_policy (
    id UUID PRIMARY KEY,
    provider VARCHAR(100) NOT NULL,
    policy_name VARCHAR(200) NOT NULL,
    snapshot_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    point_in_time_recovery BOOLEAN NOT NULL DEFAULT FALSE,
    retention_days INTEGER NOT NULL DEFAULT 35,
    rpo_minutes INTEGER,
    rto_minutes INTEGER,
    notes TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_database_backup_retention CHECK (retention_days > 0)
);

INSERT INTO database_backup_policy(id, provider, policy_name, snapshot_enabled, point_in_time_recovery, retention_days, rpo_minutes, rto_minutes, notes)
VALUES
    ('20000000-0000-0000-0000-000000000001', 'POSTGRESQL_MANAGED', 'default-database-backup-policy', TRUE, FALSE, 35, 60, 240,
     'Cloud-provider snapshots and PITR require deployment-specific RDS configuration. No unsupported AWS runtime behavior is implemented here.');

GRANT SELECT, INSERT, UPDATE, DELETE ON database_backup_policy TO herdpulse_app;
