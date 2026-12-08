CREATE OR REPLACE FUNCTION herdpulse_schema_health()
RETURNS JSONB
LANGUAGE SQL
STABLE
AS $$
    SELECT jsonb_build_object(
        'tenant_tables', (
            SELECT count(DISTINCT c.table_name)
            FROM information_schema.columns c
            WHERE c.table_schema = 'public' AND c.column_name = 'tenant_id'
        ),
        'tenant_tables_with_rls', (
            SELECT count(DISTINCT c.table_name)
            FROM information_schema.columns c
            JOIN pg_class p ON p.relname = c.table_name
            JOIN pg_namespace n ON n.oid = p.relnamespace AND n.nspname = c.table_schema
            WHERE c.table_schema = 'public' AND c.column_name = 'tenant_id' AND p.relrowsecurity
        ),
        'flyway_current_version', (
            SELECT max(version::integer)::text FROM flyway_schema_history WHERE success
        )
    );
$$;
