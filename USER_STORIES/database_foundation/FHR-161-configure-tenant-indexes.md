# FHR-161: Configure tenant indexes

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-161` |
| Epic | Database Foundation |
| Phase | Phase 1 — Multi-Tenant Database Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Database Engineer |

## User Story

**As a** database engineer,
**I want** to configure tenant indexes,
**so that** add indexes beginning with tenant_id for core lookup columns.

## Description

Add indexes beginning with tenant_id for core lookup columns.

## Database Design Details

| Item | Description |
|---|---|
| Database Area | `database configuration` |
| Purpose | Add indexes beginning with tenant_id for core lookup columns. |
| Why Required | Add indexes beginning with tenant_id for core lookup columns. |
| Key Data | `Configuration columns and indexes depend on the specific rule` |
| Tenant Isolation | Apply `tenant_id` and RLS wherever tenant-owned data is included; retain no cross-tenant rows. |
| Change Strategy | Use an immutable Flyway migration or operational database change and validate it in PostgreSQL 16. |

## Acceptance Criteria

- [x] Common tenant queries avoid full cross-tenant scans.
- [x] The schema includes `tenant_id` for tenant-owned records where applicable.
- [x] Database changes are versioned and repeatable in a fresh environment.
- [x] Invalid or conflicting records are rejected or safely handled.
- [x] The migration and entity mapping have automated test coverage.

## Implementation Tasks

- [x] Create composite tenant-first indexes
- [x] Add foreign-key and index constraints.
- [x] Add Hibernate entity and repository mapping.
- [x] Add API or seed/bootstrap handling where required.
- [x] Verify PostgreSQL RLS behavior.
- [x] Add unit or integration test coverage.

## Dependencies

- **Prerequisite:** Create core tenant tables
- **Implementation plan:** `././FEAHERD000IMPLEMENTATION_PLAN.md`
- **Technology reference:** `././TECH_STACK.md`

## Data and Security Considerations

- Every tenant-owned query must include or inherit `tenant_id` context.
- PostgreSQL RLS must remain enabled for tenant-owned tables.
- Redis and Kafka artifacts derived from this entity must use the tenant ID.
- Sensitive fields must be encrypted or excluded from logs where required.
- Audit records must identify actor, tenant, time, and mutation type.

## Definition of Done

- [x] Flyway migration is immutable, versioned, and applies reproducibly.
- [x] Entity mappings and constraints are complete.
- [x] Tenant isolation is covered by integration tests.
- [x] Indexes support required lookup patterns.
- [x] Data seed behavior is documented.
- [x] Code is peer reviewed and merged.
