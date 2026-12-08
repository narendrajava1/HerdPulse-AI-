ALTER TABLE tenants
    ADD COLUMN suspended_at TIMESTAMPTZ,
    ADD COLUMN deleted_at TIMESTAMPTZ;

CREATE UNIQUE INDEX ux_tenants_name_normalized
    ON tenants (LOWER(BTRIM(name)))
    WHERE deleted_at IS NULL;

CREATE INDEX ix_tenants_status ON tenants(status);
CREATE INDEX ix_tenants_updated_at ON tenants(updated_at);

COMMENT ON COLUMN tenants.status IS 'Tenant lifecycle status: ACTIVE, SUSPENDED, or DELETED';
COMMENT ON COLUMN tenants.suspended_at IS 'Timestamp at which the tenant was suspended';
COMMENT ON COLUMN tenants.deleted_at IS 'Timestamp at which the tenant was soft-deleted';
