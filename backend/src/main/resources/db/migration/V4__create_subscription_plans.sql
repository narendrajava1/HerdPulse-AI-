CREATE TABLE subscription_plans (
    id UUID PRIMARY KEY,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    limits JSONB NOT NULL DEFAULT '{}'::jsonb,
    entitlements JSONB NOT NULL DEFAULT '{}'::jsonb,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_subscription_plan_code CHECK (code ~ '^[A-Z0-9][A-Z0-9_-]*$'),
    CONSTRAINT chk_subscription_plan_limits_object CHECK (jsonb_typeof(limits) = 'object'),
    CONSTRAINT chk_subscription_plan_entitlements_object CHECK (jsonb_typeof(entitlements) = 'object'),
    CONSTRAINT uq_subscription_plan_code UNIQUE (code)
);

CREATE INDEX idx_subscription_plans_active ON subscription_plans(active);
CREATE INDEX idx_subscription_plans_limits_gin ON subscription_plans USING GIN (limits);
CREATE INDEX idx_subscription_plans_entitlements_gin ON subscription_plans USING GIN (entitlements);

GRANT SELECT, INSERT, UPDATE, DELETE ON subscription_plans TO herdpulse_app;
