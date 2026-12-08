# HerdPulse AI — Database Data Dictionary

PostgreSQL table and column descriptions are stored as native database metadata using `COMMENT ON TABLE` and `COMMENT ON COLUMN`. Flyway migration `V50__add_table_and_column_descriptions.sql` applies these comments consistently to local and AWS PostgreSQL databases.

## Inspecting Metadata

```sql
SELECT
    c.relname AS table_name,
    obj_description(c.oid, 'pg_class') AS table_description
FROM pg_class c
JOIN pg_namespace n ON n.oid = c.relnamespace
WHERE n.nspname = 'public'
  AND c.relkind IN ('r', 'p')
ORDER BY c.relname;

SELECT
    c.relname AS table_name,
    a.attname AS column_name,
    pg_catalog.format_type(a.atttypid, a.atttypmod) AS data_type,
    a.attnotnull AS not_null,
    col_description(c.oid, a.attnum) AS column_description
FROM pg_attribute a
JOIN pg_class c ON c.oid = a.attrelid
JOIN pg_namespace n ON n.oid = c.relnamespace
WHERE n.nspname = 'public'
  AND c.relkind IN ('r', 'p')
  AND a.attnum > 0
  AND NOT a.attisdropped
ORDER BY c.relname, a.attnum;
```

## Tables by Domain

### Tenant, Identity, and Authorization

- `tenants` — Tenant/farm SaaS account and lifecycle.
- `tenant_settings` — Tenant JSONB configuration.
- `subscription_plans` — Available plan limits and entitlements.
- `tenant_subscriptions` — Tenant-plan association and lifecycle.
- `users` — Cognito application-user mapping.
- `roles` — Reusable global authorization roles.
- `permissions` — Reusable resource/action permissions.
- `role_permissions` — Role-to-permission associations.
- `tenant_users` — Tenant-to-user role memberships.

### Livestock and Operations

- `sheds` — Shed locations.
- `animal_batches` — Herd/flock batch grouping.
- `animals` — Individual animal registry.
- `animal_lineage` — Sire/dam lineage relationships.
- `weight_records` — Weight history and ADG inputs.
- `health_records` — Health and disease events.
- `vaccinations` — Vaccination history and schedules.
- `breeding_records` — Heat, mating, and AI events.
- `pregnancy_records` — Pregnancy and due-date records.

### Milk and Meat

- `milk_collection_sessions` — Morning/evening collection periods.
- `milk_entries` — Yield, fat, SNF, and quality entries.
- `milk_deliveries` — Customer delivery quantities.
- `milk_invoices` — Milk billing invoices.
- `meat_sales` — Live or dressed meat sale transactions.

### Feed and Inventory

- `feed_formulations` — Feed ration definitions.
- `feed_ingredients` — Formulation ingredient lines.
- `feed_distribution` — Feed actually issued.
- `inventory_categories` — Configurable item categories.
- `inventory_units` — Configurable measurement units.
- `unit_conversions` — Unit conversion factors.
- `inventory_items` — Stockable inventory products.
- `inventory_batches` — Supplier purchase lots and expiry data.
- `inventory_transactions` — Immutable stock ledger.

### Finance and External Parties

- `suppliers` — Supplier/vendor master records.
- `purchase_orders` — Supplier purchase orders.
- `purchase_invoices` — Supplier bills and cost records.
- `customers` — Milk/meat customer records.
- `payment_transactions` — Payment and allocation records.

### Notifications, AI, Sync, and Audit

- `notifications` — Persisted operational alerts.
- `ai_predictions` — Tenant-isolated advisory model outputs.
- `sync_events` — Offline operation synchronization.
- `sync_conflicts` — Offline conflicts requiring resolution.
- `audit_logs` — Security and mutation audit records.
- `audit_log_archives` — Partitioned audit archive storage.

### Database Operations

- `database_seed_manifest` — Seed/reference-data manifest.
- `database_backup_policy` — Backup and recovery policy metadata.

## Required Metadata Rules

1. Every table must have a `COMMENT ON TABLE` description.
2. Every application column must have a `COMMENT ON COLUMN` description.
3. `tenant_id` must be described as the tenant ownership and RLS isolation key.
4. Foreign keys must identify the referenced table.
5. JSONB fields must describe their top-level structure or purpose.
6. Status and timestamp columns must explain their lifecycle semantics.
7. Sensitive identity fields must be identified as opaque identifiers, never passwords or tokens.
8. New migrations must add comments for new tables and columns before release.
