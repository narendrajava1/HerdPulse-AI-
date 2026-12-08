# FHR-122: Create users table

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-122` |
| Epic | Database Foundation |
| Phase | Phase 1 — Multi-Tenant Database Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Database Engineer |

## User Story

**As a** database engineer,
**I want** to create users table,
**so that** store application identity mapping to Cognito users.

## Description

Store application identity mapping to Cognito users.

## Table Details

| Item | Description |
|---|---|
| Table Name | `users` |
| Purpose | Store application identity mapping to Cognito users. |
| Why Required | Maps Cognito identities to application users and tenant membership. |
| Key Columns | `id, tenant_id, cognito_subject, email, display_name, status` |
| Tenant Isolation | Add `tenant_id` and PostgreSQL RLS policy where tenant-owned; no other tenant may read or mutate rows. |
| Relationships | Foreign keys should reference tenant, parent entity, or lookup tables only with valid tenant context. |

## Acceptance Criteria

- [x] Cognito identities map to tenant application users.
- [x] Tenant-scoped Cognito subjects and emails are unique.
- [x] Database changes are versioned with Flyway V6.
- [x] Invalid and duplicate identities are rejected safely.
- [x] Migration, lifecycle, and RLS behavior have integration test coverage.

## Implementation Tasks

- [x] Create users Flyway migration and entity
- [x] Add tenant foreign key, uniqueness, status, and lookup constraints
- [x] Add Hibernate entity, repository, and identity service mappings
- [x] Add Cognito subject and email validation
- [x] Verify PostgreSQL RLS behavior
- [x] Add integration test coverage

## Implementation Summary

- Adds Flyway migration V6 for the tenant application users table.
- Maps Cognito `sub` values to tenant-specific application identities.
- Stores normalized email and lifecycle status without storing passwords.
- Prevents duplicate Cognito subjects and emails within each tenant.
- Adds tenant RLS and composite lookup indexes.
- Adds `ApplicationUser`, `UserStatus`, repository, and service.
- No new Maven dependency is required; implementation uses existing JPA and PostgreSQL dependencies.

## Dependencies

- **Prerequisite:** Create tenants table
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
