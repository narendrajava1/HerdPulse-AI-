DO $$
DECLARE
    descriptions CONSTANT jsonb := '{
      "tenants":"Tenant/farm SaaS accounts and their lifecycle state.",
      "tenant_settings":"Tenant-specific branding, currency, units, pricing, tax, and feature configuration.",
      "subscription_plans":"Available SaaS plans with limits and feature entitlements.",
      "tenant_subscriptions":"Tenant association with a subscription plan and lifecycle status.",
      "users":"Application users mapped to Amazon Cognito identities.",
      "roles":"Reusable global authorization role definitions.",
      "permissions":"Reusable global API and UI permission definitions.",
      "role_permissions":"Association of permissions granted to roles.",
      "tenant_users":"Association of users to tenants and assigned tenant roles.",
      "sheds":"Physical or logical livestock sheds owned by a tenant.",
      "animal_batches":"Livestock flocks or herd batches assigned to sheds.",
      "animals":"Individual livestock registry records.",
      "animal_lineage":"Parent and lineage relationships for animals.",
      "weight_records":"Dated weight measurements and average-daily-gain inputs.",
      "health_records":"Veterinary, disease, treatment, and health event history.",
      "vaccinations":"Vaccination and future-dose schedule records.",
      "breeding_records":"Heat, mating, insemination, and breeding event history.",
      "pregnancy_records":"Pregnancy confirmations and calving/kidding due information.",
      "milk_collection_sessions":"Morning or evening milk collection periods.",
      "milk_entries":"Individual or aggregate milk yield and quality measurements.",
      "milk_deliveries":"Milk quantities dispatched to customers.",
      "milk_invoices":"Immutable monthly or period milk billing invoices.",
      "meat_sales":"Live-animal or dressed-meat sale transactions.",
      "feed_formulations":"Reusable feed ration definitions.",
      "feed_ingredients":"Ingredients and quantities used in feed formulations.",
      "feed_distribution":"Actual feed issued to sheds or batches.",
      "inventory_categories":"Tenant-configurable inventory categories.",
      "inventory_units":"Tenant-configurable inventory measurement units.",
      "unit_conversions":"Conversion factors between inventory units.",
      "inventory_items":"Feed, medicine, vaccine, equipment, and packaging stock items.",
      "inventory_batches":"Supplier lots with purchase, expiry, and batch metadata.",
      "inventory_transactions":"Immutable stock movement ledger entries.",
      "suppliers":"Supplier and vendor master records.",
      "purchase_orders":"Supplier purchase orders and lifecycle status.",
      "purchase_invoices":"Supplier bills linked to purchases and inventory.",
      "customers":"Milk and meat customer master records.",
      "payment_transactions":"Customer and supplier payment allocations.",
      "notifications":"Persisted tenant alerts and delivery/read state.",
      "ai_predictions":"Advisory AI outputs with model version and confidence.",
      "sync_events":"Offline client operations and synchronization status.",
      "sync_conflicts":"Conflicting offline operations requiring resolution.",
      "audit_logs":"Immutable security and business mutation audit records.",
      "audit_log_archives":"Partitioned long-term audit-log archive storage.",
      "audit_log_archives_default":"Default partition for audit-log archive rows outside explicit date partitions.",
      "database_seed_manifest":"Tracked database seed and reference-data versions.",
      "database_backup_policy":"Database backup, retention, and recovery-policy metadata."
    }'::jsonb;
    table_name text;
    table_description text;
    column_name text;
BEGIN
    FOR table_name, table_description IN
        SELECT key, value FROM jsonb_each_text(descriptions)
    LOOP
        IF to_regclass(format('public.%I', table_name)) IS NOT NULL THEN
            EXECUTE format('COMMENT ON TABLE public.%I IS %L', table_name, table_description);

            FOR column_name IN
                SELECT a.attname
                FROM pg_attribute a
                JOIN pg_class c ON c.oid = a.attrelid
                JOIN pg_namespace n ON n.oid = c.relnamespace
                WHERE n.nspname = 'public'
                  AND c.relname = table_name
                  AND a.attnum > 0
                  AND NOT a.attisdropped
            LOOP
                EXECUTE format(
                    'COMMENT ON COLUMN public.%I.%I IS %L',
                    table_name,
                    column_name,
                    CASE
                        WHEN column_name = 'tenant_id' THEN 'Tenant/farm UUID that owns this row and provides the PostgreSQL RLS isolation key.'
                        WHEN column_name = 'id' THEN 'Immutable UUID primary key.'
                        WHEN column_name LIKE '%_id' THEN 'Foreign-key UUID reference to the related entity.'
                        WHEN column_name LIKE '%_at' THEN 'UTC timestamp recording this lifecycle or event time.'
                        WHEN column_name LIKE '%_date' THEN 'Business date associated with this record.'
                        WHEN column_name = 'status' THEN 'Lifecycle or workflow status for this record.'
                        WHEN column_name = 'active' THEN 'Whether this reference or configuration record is active.'
                        WHEN column_name = 'deleted_at' THEN 'Timestamp of soft deletion; NULL when the record is not deleted.'
                        WHEN column_name = 'created_at' THEN 'Timestamp when this row was created.'
                        WHEN column_name = 'updated_at' THEN 'Timestamp when this row was last updated.'
                        WHEN column_name = 'settings' THEN 'JSONB object containing tenant-specific configuration values.'
                        WHEN column_name = 'limits' THEN 'JSONB object containing plan or operation limits.'
                        WHEN column_name = 'entitlements' THEN 'JSONB object containing feature entitlements.'
                        WHEN column_name = 'cognito_subject' THEN 'Opaque Cognito subject identifier; this column does not store a password or access token.'
                        WHEN column_name = 'email' THEN 'Email address or contact identifier for the associated user or party.'
                        WHEN column_name = 'name' THEN 'Human-readable name for this record.'
                        WHEN column_name = 'code' THEN 'Stable uppercase code used for lookup and validation.'
                        WHEN column_name = 'description' THEN 'Human-readable description or explanatory text.'
                        WHEN column_name = 'metadata' THEN 'JSONB metadata associated with this operational record.'
                        ELSE 'Business data column for ' || table_name || '.'
                    END
                );
            END LOOP;
        END IF;
    END LOOP;
END $$;
