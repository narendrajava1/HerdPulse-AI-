# FHR-124: Create permissions table

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-124` |
| Epic | Database Foundation |
| Phase | Phase 1 — Multi-Tenant Database Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Database Engineer |

## User Story

**As a** database engineer,
**I want** to create permissions table,
**so that** define granular authorization permissions.

## Description

Define granular authorization permissions.

## Table Details

| Item | Description |
|---|---|
| Table Name | `permissions` |
| Purpose | Define granular authorization permissions. |
| Why Required | Defines granular authorization capabilities used for API and UI access checks. |
| Key Columns | `id, code, name, resource, action` |
| Tenant Isolation | Add `tenant_id` and PostgreSQL RLS policy where tenant-owned; no other tenant may read or mutate rows. |
| Relationships | Foreign keys should reference tenant, parent entity, or lookup tables only with valid tenant context. |

## Acceptance Criteria

- [x] Permissions describe resource and action combinations.
- [x] Permission codes and resource/action pairs are unique.
- [x] Database changes are versioned with Flyway V8.
- [x] Invalid and duplicate permissions are rejected safely.
- [x] Migration and entity mapping have integration test coverage.

## Implementation Tasks

- [x] Create permissions Flyway migration
- [x] Add code, resource/action, active, and lookup constraints
- [x] Add Hibernate entity, repository, and permission service mappings
- [x] Add permission normalization and duplicate validation
- [x] Verify global permission lookup behavior
- [x] Add integration test coverage

## Implementation Summary

- Adds Flyway migration V8 for the global permissions table.
- Stores permission code, resource, action, and active status.
- Supports CREATE, READ, UPDATE, DELETE, APPROVE, and EXPORT actions.
- Prevents duplicate permission codes and duplicate resource/action combinations.
- Adds Hibernate `Permission`, `PermissionAction`, repository, and service mappings.
- Permissions are global reusable authorization definitions and do not require tenant RLS.
- No new Maven dependency is required; implementation uses existing JPA and PostgreSQL dependencies.

## Dependencies

- **Prerequisite:** Create roles table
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
