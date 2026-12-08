ALTER TABLE tenant_settings
    ADD CONSTRAINT chk_tenant_settings_object
    CHECK (jsonb_typeof(settings) = 'object');

CREATE INDEX idx_tenant_settings_gin
    ON tenant_settings USING GIN (settings);

CREATE OR REPLACE FUNCTION set_tenant_settings_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_tenant_settings_updated_at
    BEFORE UPDATE ON tenant_settings
    FOR EACH ROW
    EXECUTE FUNCTION set_tenant_settings_updated_at();
