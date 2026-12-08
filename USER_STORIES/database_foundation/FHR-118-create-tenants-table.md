# FHR-118: Create tenants table

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-118` |
| Epic | Database Foundation |
| Phase | Phase 1 — Multi-Tenant Database Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Platform Engineer |

## User Story

**As a** platform engineer,
**I want** to create tenants table,
**so that** store tenant identity and subscription lifecycle.

## Description

Store tenant identity and subscription lifecycle.

## Table Details

| Item | Description |
|---|---|
| Table Name | `tenants` |
| Purpose | Store tenant identity and subscription lifecycle. |
| Why Required | Stores the identity and lifecycle of every SaaS tenant and is the root entity for tenant isolation. |
| Key Columns | `id, name, status, suspended_at, deleted_at, created_at, updated_at` |
| Tenant Isolation | Add `tenant_id` and PostgreSQL RLS policy where tenant-owned; no other tenant may read or mutate rows. |
| Relationships | Foreign keys should reference tenant, parent entity, or lookup tables only with valid tenant context. |

## Acceptance Criteria

- [x] A tenant can be created, suspended, activated, soft-deleted, and uniquely identified.
- [x] Duplicate tenant names are rejected case-insensitively.
- [x] Database changes are versioned and repeatable through Flyway.
- [x] Invalid and deleted lifecycle transitions are safely handled.
- [x] Migration and lifecycle entity mapping have integration test coverage.

## Implementation Tasks

- [x] Create tenants entity and Flyway migration
- [x] Add lifecycle timestamps, status constraints, and indexes
- [x] Add Hibernate entity, repository, and tenant service mappings
- [x] Add normalized unique tenant-name constraint
- [x] Verify PostgreSQL RLS behavior
- [x] Add lifecycle and duplicate-name integration test coverage

## Implementation Summary

- Builds on FHR-117 Flyway foundation and tenant RLS migration.
- Adds `V2__extend_tenants_lifecycle.sql` with suspended/deleted timestamps and tenant indexes.
- Adds normalized case-insensitive tenant-name uniqueness.
- Adds `TenantStatus`, lifecycle transitions, repository lookup, and `TenantService`.
- No new Maven dependency is required; implementation uses existing Spring Boot, JPA, and PostgreSQL dependencies.

## Dependencies

- **Prerequisite:** Database migration tooling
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
