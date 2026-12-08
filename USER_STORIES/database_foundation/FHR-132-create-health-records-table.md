# FHR-132: Create health records table

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-132` |
| Epic | Database Foundation |
| Phase | Phase 1 — Multi-Tenant Database Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Database Engineer |

## User Story

**As a** database engineer,
**I want** to create health records table,
**so that** store disease, treatment, and general health events.

## Description

Store disease, treatment, and general health events.

## Table Details

| Item | Description |
|---|---|
| Table Name | `health_records` |
| Purpose | Store disease, treatment, and general health events. |
| Why Required | Stores general disease and veterinary health history. |
| Key Columns | `id, tenant_id, animal_id, record_type, diagnosis, treatment, recorded_at` |
| Tenant Isolation | Add `tenant_id` and PostgreSQL RLS policy where tenant-owned; no other tenant may read or mutate rows. |
| Relationships | Foreign keys should reference tenant, parent entity, or lookup tables only with valid tenant context. |

## Acceptance Criteria

- [x] An animal has a chronological health history.
- [x] The schema includes `tenant_id` for tenant-owned records where applicable.
- [x] Database changes are versioned and repeatable in a fresh environment.
- [x] Invalid or conflicting records are rejected or safely handled.
- [x] The migration and entity mapping have automated test coverage.

## Implementation Tasks

- [x] Create health_records migration
- [x] Add foreign-key and index constraints.
- [x] Add Hibernate entity and repository mapping.
- [x] Add API or seed/bootstrap handling where required.
- [x] Verify PostgreSQL RLS behavior.
- [x] Add unit or integration test coverage.

## Dependencies

- **Prerequisite:** Create animals table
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
