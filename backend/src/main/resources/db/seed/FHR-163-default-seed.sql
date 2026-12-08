-- Optional local/test seed script. Safe to rerun.
-- System roles are seeded by earlier migrations.
INSERT INTO inventory_categories(id, tenant_id, code, name, active)
SELECT gen_random_uuid(), t.id, 'FEED', 'Feed', TRUE
FROM tenants t
ON CONFLICT DO NOTHING;

INSERT INTO inventory_units(id, tenant_id, code, name, is_base_unit)
SELECT gen_random_uuid(), t.id, 'KG', 'Kilogram', TRUE
FROM tenants t
ON CONFLICT DO NOTHING;
