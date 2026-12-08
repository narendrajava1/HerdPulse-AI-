# FHR-166: Create table and column descriptions

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-166` |
| Epic | Database Foundation |
| Phase | Phase 1 — Multi-Tenant Database Foundation |
| Priority | Must have |
| Size | Medium |
| Status | In Review |
| Primary Actor | Database Engineer |

## User Story

**As a** database engineer,
**I want** to add descriptions for all database tables and columns,
**so that** developers, administrators, auditors, and AI/reporting tools can understand every table and field without relying on tribal knowledge.

## Description

Create a maintained PostgreSQL data dictionary for the HerdPulse database. Add human-readable descriptions to all physical tables and all user-facing or security-sensitive columns, and provide a generated or version-controlled index that developers can review.

The data dictionary should cover:

- Tenant and subscription tables
- Cognito user identity and authorization tables
- Shed, livestock, lineage, weight, health, and breeding tables
- Milk, meat, feed, inventory, and supplier/customer tables
- Finance, audit, notifications, AI predictions, and offline sync tables
- RLS, partitioning, and operational infrastructure columns

## Database Design Details

| Item | Description |
|---|---|
| Database Area | `PostgreSQL table and column metadata / data dictionary` |
| Table Scope | Every tenant-owned, reference, audit, reporting, sync, and configuration table |
| Purpose | Explain the meaning, ownership, use, constraints, and relationships of all database objects |
| Why Required | Database descriptions reduce onboarding time, prevent incorrect field usage, support documentation and auditing, and improve reporting or AI feature design |
| Key Metadata | `table name, table purpose, column name, data type, nullability, default, foreign key, tenant ownership, RLS status, and business description` |
| PostgreSQL Feature | Use `COMMENT ON TABLE` and `COMMENT ON COLUMN` for database-native documentation |
| Tenant Isolation | Descriptions must explicitly identify tenant-owned columns and the `tenant_id` isolation key |
| Change Strategy | Maintain descriptions in versioned Flyway migrations and validate they exist before deployment |

## Acceptance Criteria

- [x] Every application table has a PostgreSQL table description.
- [x] Every application column has a concise PostgreSQL column description.
- [ ] `tenant_id` columns explain tenant ownership and isolation.
- [ ] Foreign-key columns explain the referenced table and relationship.
- [ ] Audit, status, timestamp, JSONB, RLS, and soft-delete columns explain their lifecycle meaning.
- [ ] Sensitive identity fields describe whether they contain identifiers, not passwords or secrets.
- [x] A maintained Markdown data-dictionary report lists all database tables and provides metadata-query instructions.
- [x] Missing table or column descriptions are detected by a schema-health test.
- [x] Database descriptions are included in migration version control and reproduced in local and AWS databases.
- [ ] Documentation can be regenerated without changing application code or business data.

## Implementation Tasks

- [ ] Create a Flyway migration for `COMMENT ON TABLE` statements.
- [ ] Create `COMMENT ON COLUMN` statements for every current table.
- [ ] Group comments by domain: identity, tenant, livestock, health, milk, meat, feed, inventory, finance, sync, audit, and AI.
- [ ] Add comments for primary keys, tenant IDs, foreign keys, status fields, timestamps, JSONB fields, and soft-delete fields.
- [ ] Define a PostgreSQL query that returns table and column descriptions.
- [ ] Generate or maintain `DATABASE_DATA_DICTIONARY.md` from the approved schema.
- [ ] Add a Maven or PostgreSQL schema test that finds tables or columns missing descriptions.
- [ ] Exclude infrastructure-only schemas or explicitly document them as internal.
- [ ] Verify comments appear in PostgreSQL metadata after fresh migration and in a migrated database.
- [ ] Document the update process for future migrations and newly added columns.

## PostgreSQL Comments

Use native database comments, for example:

```sql
COMMENT ON TABLE tenants IS
    'Stores tenant/farm SaaS accounts and their lifecycle status.';

COMMENT ON COLUMN tenants.id IS
    'Immutable UUID primary key identifying the tenant/farm.';

COMMENT ON COLUMN tenants.status IS
    'Tenant lifecycle status: ACTIVE, SUSPENDED, or DELETED.';

COMMENT ON COLUMN tenants.deleted_at IS
    'Timestamp when the tenant was soft-deleted; NULL while active or suspended.';
```

For JSONB fields, describe the expected top-level keys:

```sql
COMMENT ON COLUMN tenant_settings.settings IS
    'Tenant JSONB configuration containing branding, currency, units, tax, pricing, notification, and feature settings.';

COMMENT ON COLUMN subscription_plans.limits IS
    'Tenant plan JSONB limits such as maximum animals, users, sheds, and storage.';

COMMENT ON COLUMN subscription_plans.entitlements IS
    'Tenant plan JSONB feature flags and entitlement values.';
```

## Data Dictionary Output

Add or generate a repository document such as:

```text
DATABASE_DATA_DICTIONARY.md
```

Each table entry should include:

| Column | Data Type | Nullable | Description |
|---|---|---|---|
| `tenant_id` | UUID | No | Tenant/farm that owns this row |

The data-dictionary document should be generated from PostgreSQL metadata where possible and should identify:

- Table purpose
- Primary and foreign keys
- Tenant ownership
- RLS status
- Index purpose
- Sensitive or privacy-sensitive fields
- Required seed/reference data

## Dependencies

- **Prerequisite:** FHR-117 Flyway migration tooling
- **Prerequisite:** FHR-160 RLS configured for tenant tables
- **Prerequisite:** FHR-165 schema health check
- **Prerequisite:** FHR-117 through FHR-165 database schemas exist
- **Implementation plan:** `././FEAHERD000IMPLEMENTATION_PLAN.md`
- **Technology reference:** `././TECH_STACK.md`

## Data and Security Considerations

- Comments must not contain secrets, passwords, Cognito tokens, encryption keys, or sensitive customer values.
- Cognito subject columns should be identified as opaque identity identifiers, not passwords.
- Tenant-owned tables must link descriptions to `tenant_id` isolation behavior.
- Audit fields must distinguish actor ID, action, before value, after value, and event time.
- JSONB descriptions should identify the expected structure without embedding tenant-specific data.
- Data-dictionary exports must not expose live database values, credentials, or confidential records.

## Definition of Done

- [ ] Every table has a PostgreSQL comment.
- [ ] Every column has a PostgreSQL comment.
- [ ] Data-dictionary documentation is generated or reviewed.
- [ ] Missing-description validation fails CI for new undocumented objects.
- [ ] Local and AWS migrations both apply and preserve comments.
- [ ] No secrets or live tenant values appear in comments or reports.
- [ ] Story is peer reviewed and merged.
