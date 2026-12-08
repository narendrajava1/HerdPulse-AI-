CREATE TABLE database_seed_manifest (
    seed_name VARCHAR(100) PRIMARY KEY,
    checksum VARCHAR(64),
    description VARCHAR(1000),
    applied BOOLEAN NOT NULL DEFAULT TRUE,
    applied_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO database_seed_manifest(seed_name, checksum, description)
VALUES
    ('default-system-roles', NULL, 'System roles and authorization roles'),
    ('default-inventory-categories', NULL, 'Tenant seed categories for feed, medicine, and equipment'),
    ('default-inventory-units', NULL, 'Tenant seed units for weight and volume'),
    ('local-test-tenant', NULL, 'Optional local test tenant seed only'),
    ('seed-verification', NULL, 'Seed manifest and idempotency verification');

GRANT SELECT, INSERT, UPDATE, DELETE ON database_seed_manifest TO herdpulse_app;
