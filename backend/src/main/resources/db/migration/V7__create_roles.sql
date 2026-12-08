CREATE TABLE roles (
    id UUID PRIMARY KEY,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    system_role BOOLEAN NOT NULL DEFAULT TRUE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_roles_code UNIQUE (code),
    CONSTRAINT chk_roles_code CHECK (code ~ '^[A-Z0-9][A-Z0-9_-]*$')
);

CREATE INDEX idx_roles_active ON roles(active);
CREATE INDEX idx_roles_system_role ON roles(system_role);

INSERT INTO roles (id, code, name, description, system_role, active)
VALUES
    ('10000000-0000-0000-0000-000000000001', 'SUPER_ADMIN', 'Super Admin', 'Global platform administrator', TRUE, TRUE),
    ('10000000-0000-0000-0000-000000000002', 'FARM_OWNER', 'Farm Owner', 'Tenant farm owner with full tenant administration', TRUE, TRUE),
    ('10000000-0000-0000-0000-000000000003', 'SHED_SUPERVISOR', 'Shed Supervisor', 'Supervises shed, milk, feed, and worker operations', TRUE, TRUE),
    ('10000000-0000-0000-0000-000000000004', 'VETERINARIAN', 'Veterinarian', 'Manages health, vaccination, breeding, and treatment records', TRUE, TRUE),
    ('10000000-0000-0000-0000-000000000005', 'ACCOUNTANT', 'Accountant', 'Manages billing, payments, expenses, and financial reports', TRUE, TRUE),
    ('10000000-0000-0000-0000-000000000006', 'FARM_WORKER', 'Farm Worker', 'Performs permitted daily operational data entry', TRUE, TRUE);

GRANT SELECT, INSERT, UPDATE, DELETE ON roles TO herdpulse_app;
