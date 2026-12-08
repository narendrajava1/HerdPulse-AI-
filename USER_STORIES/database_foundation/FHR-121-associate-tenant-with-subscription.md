# FHR-121: Associate tenant with subscription

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-121` |
| Epic | Database Foundation |
| Phase | Phase 1 — Multi-Tenant Database Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Database Engineer |

## User Story

**As a** database engineer,
**I want** to associate tenant with subscription,
**so that** link each tenant to a subscription and its lifecycle status.

## Description

Link each tenant to a subscription and its lifecycle status.

## Table Details

| Item | Description |
|---|---|
| Table Name | `tenant_subscriptions` |
| Purpose | Link each tenant to a subscription and its lifecycle status. |
| Why Required | Links a tenant to a subscription plan and retains the complete subscription lifecycle for billing and access-control decisions. |
| Key Columns | `tenant_id, plan_id, status, starts_at, ends_at, cancelled_at` |
| Tenant Isolation | Add `tenant_id` and PostgreSQL RLS policy where tenant-owned; no other tenant may read or mutate rows. |
| Relationships | Foreign keys should reference tenant, parent entity, or lookup tables only with valid tenant context. |

## Acceptance Criteria

- [x] Tenant subscriptions can be queried and audited.
- [x] One tenant can have only one active, trial, or paused subscription.
- [x] Database changes are versioned and repeatable with Flyway V5.
- [x] Invalid, duplicate, inactive, and date-conflicting subscriptions are rejected safely.
- [x] Migration and lifecycle mapping have integration test coverage.

## Implementation Tasks

- [x] Add tenant-plan relationship and lifecycle status fields
- [x] Add foreign-key, unique-active, and lookup index constraints
- [x] Add Hibernate entity, repository, and service mappings
- [x] Add associate, pause, activate, cancel, and history operations
- [x] Verify PostgreSQL RLS behavior
- [x] Add integration test coverage

## Implementation Summary

- Adds Flyway migration V5 for `tenant_subscriptions`.
- Links each subscription to tenant and subscription-plan foreign keys.
- Adds trial, active, paused, cancelled, and expired lifecycle states.
- Prevents multiple active, trial, or paused subscriptions for one tenant.
- Adds tenant RLS policy and lookup indexes.
- Adds `TenantSubscription`, repository, status enum, and service.
- No new Maven dependency is required; implementation uses existing JPA, PostgreSQL, and Flyway dependencies.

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
