DO $$
DECLARE
    r record;
BEGIN
    FOR r IN
        SELECT c.table_name
        FROM information_schema.columns c
        JOIN information_schema.tables t
          ON t.table_schema = c.table_schema
         AND t.table_name = c.table_name
        WHERE c.table_schema = 'public'
          AND c.column_name = 'tenant_id'
          AND t.table_type = 'BASE TABLE'
          AND c.table_name NOT LIKE 'flyway_%'
    LOOP
        EXECUTE format(
            'ALTER TABLE public.%I ALTER COLUMN tenant_id SET NOT NULL',
            r.table_name
        );
        EXECUTE format('ALTER TABLE public.%I ENABLE ROW LEVEL SECURITY', r.table_name);
        EXECUTE format('ALTER TABLE public.%I FORCE ROW LEVEL SECURITY', r.table_name);
    END LOOP;
END $$;

CREATE OR REPLACE FUNCTION herdpulse_tenant_policy_health()
RETURNS jsonb
LANGUAGE sql
STABLE
AS $$
    SELECT jsonb_build_object(
        'tenant_id_tables', (
            SELECT count(*)
            FROM information_schema.columns c
            JOIN pg_class pc ON pc.relname = c.table_name
            JOIN pg_namespace pn ON pn.oid = pc.relnamespace
            WHERE c.table_schema = 'public'
              AND pn.nspname = 'public'
              AND c.column_name = 'tenant_id'
              AND c.table_name NOT LIKE 'flyway_%'
              AND NOT pc.relispartition
        ),
        'tables_missing_rls', (
            SELECT count(*)
            FROM information_schema.columns c
            JOIN pg_class pc ON pc.relname = c.table_name
            JOIN pg_namespace pn ON pn.oid = pc.relnamespace
            JOIN pg_tables pt ON pt.tablename = c.table_name AND pt.schemaname = 'public'
            WHERE c.table_schema = 'public'
              AND c.column_name = 'tenant_id'
              AND c.table_name NOT LIKE 'flyway_%'
              AND NOT pc.relispartition
              AND NOT pc.relrowsecurity
        ),
        'tables_missing_tenant_policy', (
            SELECT count(*)
            FROM information_schema.columns c
            JOIN pg_class pc ON pc.relname = c.table_name
            JOIN pg_namespace pn ON pn.oid = pc.relnamespace
            WHERE c.table_schema = 'public'
              AND pn.nspname = 'public'
              AND c.column_name = 'tenant_id'
              AND c.table_name NOT LIKE 'flyway_%'
              AND NOT pc.relispartition
              AND NOT EXISTS (
                  SELECT 1
                  FROM pg_policies p
                  WHERE p.schemaname = 'public'
                    AND p.tablename = c.table_name
              )
        )
    );
$$;
