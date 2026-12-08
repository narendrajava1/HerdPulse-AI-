DO $$
DECLARE
    r record;
    index_name text;
BEGIN
    FOR r IN
        SELECT DISTINCT c.table_name
        FROM information_schema.columns c
        WHERE c.table_schema = 'public'
          AND c.column_name = 'tenant_id'
    LOOP
        index_name := 'idx_' || r.table_name || '_tenant_lookup';
        IF NOT EXISTS (
            SELECT 1 FROM pg_indexes
            WHERE schemaname = 'public'
              AND indexname = index_name
        ) THEN
            EXECUTE format('CREATE INDEX %I ON %I (tenant_id)', index_name, r.table_name);
        END IF;
    END LOOP;
END $$;
