# FHR-120: Create subscription plans table

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-120` |
| Epic | Database Foundation |
| Phase | Phase 1 — Multi-Tenant Database Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Database Engineer |

## User Story

**As a** database engineer,
**I want** to create subscription plans table,
**so that** define available SaaS plans and entitlements.

## Description

Define available SaaS plans and entitlements.

## Table Details

| Item | Description |
|---|---|
| Table Name | `subscription_plans` |
| Purpose | Define available SaaS plans and entitlements. |
| Why Required | Defines available SaaS plans, limits, pricing-tier features, and entitlement metadata. |
| Key Columns | `id, code, name, limits, entitlements, active` |
| Tenant Isolation | Add `tenant_id` and PostgreSQL RLS policy where tenant-owned; no other tenant may read or mutate rows. |
| Relationships | Foreign keys should reference tenant, parent entity, or lookup tables only with valid tenant context. |

## Acceptance Criteria

- [x] Plan records contain limits and feature entitlements.
- [x] Plan codes are unique and normalized.
- [x] Database changes are versioned and repeatable with Flyway V4.
- [x] Invalid or duplicate plans are rejected safely.
- [x] Migration and entity mapping have integration test coverage.

## Implementation Tasks

- [x] Create subscription_plans Flyway migration
- [x] Add JSON object, code, active, and lookup constraints
- [x] Add Hibernate entity and repository mapping
- [x] Add plan create and deactivate service operations
- [x] Verify migration and duplicate-code behavior
- [x] Add integration test coverage

## Implementation Summary

- Adds Flyway migration V4 for subscription plans.
- Stores plan limits and feature entitlements as validated PostgreSQL JSONB objects.
- Adds GIN indexes for JSONB lookup and active/status indexes.
- Adds normalized, unique plan codes and lifecycle timestamps.
- Adds `SubscriptionPlan`, repository, and service for create/deactivate operations.
- No new Maven dependency is required; implementation uses existing JPA and PostgreSQL support.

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
