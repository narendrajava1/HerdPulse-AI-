# FHR-119: Create tenant settings table

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-119` |
| Epic | Database Foundation |
| Phase | Phase 1 — Multi-Tenant Database Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Database Engineer |

## User Story

**As a** database engineer,
**I want** to create tenant settings table,
**so that** store tenant JSONB configuration and feature settings.

## Description

Store tenant JSONB configuration and feature settings.

## Table Details

| Item | Description |
|---|---|
| Table Name | `tenant_settings` |
| Purpose | Store tenant JSONB configuration and feature settings. |
| Why Required | Stores tenant-specific branding, currency, units, tax, pricing, notification, and feature configuration as JSONB. |
| Key Columns | `tenant_id, settings, created_at, updated_at` |
| Tenant Isolation | Add `tenant_id` and PostgreSQL RLS policy where tenant-owned; no other tenant may read or mutate rows. |
| Relationships | Foreign keys should reference tenant, parent entity, or lookup tables only with valid tenant context. |

## Acceptance Criteria

- [x] A tenant can save branding, currency, units, and pricing settings.
- [x] Settings are stored as a JSON object under the tenant ID.
- [x] Database changes are versioned through Flyway V3.
- [x] Invalid non-object settings are rejected safely.
- [x] Migration and settings service have integration test coverage.

## Implementation Tasks

- [x] Create tenant_settings Flyway migration and service
- [x] Add JSON object, GIN, and updated-at constraints
- [x] Add Hibernate entity and repository mapping
- [x] Add replace and merge settings operations
- [x] Verify PostgreSQL RLS behavior
- [x] Add unit or integration test coverage

## Implementation Summary

- Extends the tenant foundation with Flyway migration V3.
- Adds a JSON-object constraint and GIN index for tenant configuration lookup.
- Adds an updated-at trigger for tenant settings mutations.
- Adds `TenantSettingsService` for save, merge, and read operations.
- Extends integration coverage for branding, currency, units, merge, and invalid settings.
- No new Maven dependency is required; uses existing JPA and PostgreSQL JSON support.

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
