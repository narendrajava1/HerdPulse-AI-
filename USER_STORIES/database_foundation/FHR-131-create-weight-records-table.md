# FHR-131: Create weight records table

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-131` |
| Epic | Database Foundation |
| Phase | Phase 1 — Multi-Tenant Database Foundation |
| Priority | Must have |
| Size | Small |
| Status | Backlog |
| Primary Actor | Database Engineer |

## User Story

**As a** database engineer,
**I want** to create weight records table,
**so that** store dated animal and batch weight measurements.

## Description

Store dated animal and batch weight measurements.

## Table Details

| Item | Description |
|---|---|
| Table Name | `weight_records` |
| Purpose | Store dated animal and batch weight measurements. |
| Why Required | Stores dated weight history used for growth, ADG, and meat-sale decisions. |
| Key Columns | `id, tenant_id, animal_id, weight, unit, measured_at` |
| Tenant Isolation | Add `tenant_id` and PostgreSQL RLS policy where tenant-owned; no other tenant may read or mutate rows. |
| Relationships | Foreign keys should reference tenant, parent entity, or lookup tables only with valid tenant context. |

## Acceptance Criteria

- [ ] Weight history is ordered and tenant isolated.
- [ ] The schema includes `tenant_id` for tenant-owned records where applicable.
- [ ] Database changes are versioned and repeatable in a fresh environment.
- [ ] Invalid or conflicting records are rejected or safely handled.
- [ ] The migration and entity mapping have automated test coverage.

## Implementation Tasks

- [ ] Create weight_records migration
- [ ] Add foreign-key and index constraints.
- [ ] Add Hibernate entity and repository mapping.
- [ ] Add API or seed/bootstrap handling where required.
- [ ] Verify PostgreSQL RLS behavior.
- [ ] Add unit or integration test coverage.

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

- [ ] Flyway migration is immutable, versioned, and applies reproducibly.
- [ ] Entity mappings and constraints are complete.
- [ ] Tenant isolation is covered by integration tests.
- [ ] Indexes support required lookup patterns.
- [ ] Data seed behavior is documented.
- [ ] Code is peer reviewed and merged.
