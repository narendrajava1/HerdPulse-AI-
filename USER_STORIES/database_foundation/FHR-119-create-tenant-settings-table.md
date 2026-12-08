# FHR-119: Create tenant settings table

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-119` |
| Epic | Database Foundation |
| Phase | Phase 1 — Multi-Tenant Database Foundation |
| Priority | Must have |
| Size | Small |
| Status | Backlog |
| Primary Actor | Database Engineer |

## User Story

**As a** database engineer,
**I want** to create tenant settings table,
**so that** store tenant JSONB configuration and feature settings.

## Description

Store tenant JSONB configuration and feature settings.

## Acceptance Criteria

- [ ] A tenant can save branding, currency, units, and pricing settings.
- [ ] The schema includes `tenant_id` for tenant-owned records where applicable.
- [ ] Database changes are versioned and repeatable in a fresh environment.
- [ ] Invalid or conflicting records are rejected or safely handled.
- [ ] The migration and entity mapping have automated test coverage.

## Implementation Tasks

- [ ] Create tenant_settings migration and service
- [ ] Add foreign-key and index constraints.
- [ ] Add Hibernate entity and repository mapping.
- [ ] Add API or seed/bootstrap handling where required.
- [ ] Verify PostgreSQL RLS behavior.
- [ ] Add unit or integration test coverage.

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
