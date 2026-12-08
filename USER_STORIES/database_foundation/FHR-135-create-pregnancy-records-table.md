# FHR-135: Create pregnancy records table

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-135` |
| Epic | Database Foundation |
| Phase | Phase 1 — Multi-Tenant Database Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Database Engineer |

## User Story

**As a** database engineer,
**I want** to create pregnancy records table,
**so that** store pregnancy state and due-date metadata.

## Description

Store pregnancy state and due-date metadata.

## Table Details

| Item | Description |
|---|---|
| Table Name | `pregnancy_records` |
| Purpose | Store pregnancy state and due-date metadata. |
| Why Required | Tracks pregnancy and expected calving or kidding dates. |
| Key Columns | `id, tenant_id, animal_id, breeding_record_id, status, confirmed_at, due_at` |
| Tenant Isolation | Add `tenant_id` and PostgreSQL RLS policy where tenant-owned; no other tenant may read or mutate rows. |
| Relationships | Foreign keys should reference tenant, parent entity, or lookup tables only with valid tenant context. |

## Acceptance Criteria

- [x] Pregnancy status and dates are available to dashboards.
- [x] The schema includes `tenant_id` for tenant-owned records where applicable.
- [x] Database changes are versioned and repeatable in a fresh environment.
- [x] Invalid or conflicting records are rejected or safely handled.
- [x] The migration and entity mapping have automated test coverage.

## Implementation Tasks

- [x] Create pregnancy_records migration
- [x] Add foreign-key and index constraints.
- [x] Add Hibernate entity and repository mapping.
- [x] Add API or seed/bootstrap handling where required.
- [x] Verify PostgreSQL RLS behavior.
- [x] Add unit or integration test coverage.

## Dependencies

- **Prerequisite:** Create breeding records table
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
