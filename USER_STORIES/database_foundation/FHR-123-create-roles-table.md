# FHR-123: Create roles table

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-123` |
| Epic | Database Foundation |
| Phase | Phase 1 — Multi-Tenant Database Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Database Engineer |

## User Story

**As a** database engineer,
**I want** to create roles table,
**so that** define system roles such as owner, supervisor, vet, worker, and accountant.

## Description

Define system roles such as owner, supervisor, vet, worker, and accountant.

## Table Details

| Item | Description |
|---|---|
| Table Name | `roles` |
| Purpose | Define system roles such as owner, supervisor, vet, worker, and accountant. |
| Why Required | Defines reusable system roles such as owner, supervisor, veterinarian, accountant, and worker. |
| Key Columns | `id, code, name, description` |
| Tenant Isolation | Add `tenant_id` and PostgreSQL RLS policy where tenant-owned; no other tenant may read or mutate rows. |
| Relationships | Foreign keys should reference tenant, parent entity, or lookup tables only with valid tenant context. |

## Acceptance Criteria

- [x] Roles can be assigned consistently to users.
- [x] Global system roles are seeded and unique.
- [x] Database changes are versioned with Flyway V7.
- [x] Invalid and duplicate role codes are rejected safely.
- [x] Migration and role entity mapping have integration test coverage.

## Implementation Tasks

- [x] Create roles Flyway migration and seed data
- [x] Add unique code, active, and system-role constraints
- [x] Add Hibernate entity, repository, and role service mappings
- [x] Add role lookup and duplicate-code validation
- [x] Verify global role seed behavior
- [x] Add integration test coverage

## Implementation Summary

- Adds Flyway migration V7 for the global roles lookup table.
- Seeds Super Admin, Farm Owner, Shed Supervisor, Veterinarian, Accountant, and Farm Worker roles.
- Stores unique role codes and system-role metadata.
- Adds Hibernate `Role`, `RoleCode`, repository, and service mappings.
- Roles are global reusable authorization templates and do not require tenant RLS.
- No new Maven dependency is required; implementation uses existing JPA and PostgreSQL dependencies.

## Dependencies

- **Prerequisite:** Create users table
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
