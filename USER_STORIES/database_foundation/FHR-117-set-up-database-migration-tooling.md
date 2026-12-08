# FHR-117: Set up Flyway database migration tooling

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-117` |
| Epic | Database Foundation |
| Phase | Phase 1 — Multi-Tenant Database Foundation |
| Priority | Must have |
| Size | Small |
| Status | Backlog |
| Primary Actor | Platform Engineer |

## User Story

**As a** platform engineer,
**I want** to set up Flyway migration tooling,
**so that** versioned, auditable PostgreSQL migrations run consistently across local and AWS environments.

## Description

Configure Flyway for PostgreSQL migrations in all environments.

## Acceptance Criteria

- [ ] A Flyway versioned migration runs repeatably and can be reproduced.
- [ ] The schema includes `tenant_id` for tenant-owned records where applicable.
- [ ] Database changes are versioned and repeatable in a fresh environment.
- [ ] Invalid or conflicting records are rejected or safely handled.
- [ ] The Flyway migration and entity mapping have automated test coverage.

## Implementation Tasks

- [ ] Configure Flyway with PostgreSQL and local migration bootstrap
- [ ] Configure Flyway migration locations and checksum validation
- [ ] Configure Hibernate validation mode instead of schema creation
- [ ] Add foreign-key and index constraints.
- [ ] Add Hibernate entity and repository mapping.
- [ ] Add API or seed/bootstrap handling where required.
- [ ] Verify PostgreSQL RLS behavior.
- [ ] Add unit or integration test coverage.

## Dependencies

- **Prerequisite:** PostgreSQL infrastructure
- **Implementation plan:** `././FEAHERD000IMPLEMENTATION_PLAN.md`
- **Technology reference:** `././TECH_STACK.md`

## Data and Security Considerations

- Every tenant-owned query must include or inherit `tenant_id` context.
- PostgreSQL RLS must remain enabled for tenant-owned tables.
- Redis and Kafka artifacts derived from this entity must use the tenant ID.
- Sensitive fields must be encrypted or excluded from logs where required.
- Audit records must identify actor, tenant, time, and mutation type.

## Definition of Done

- [ ] Migration is committed and runs safely and reproducibly forward.
- [ ] Entity mappings and constraints are complete.
- [ ] Tenant isolation is covered by integration tests.
- [ ] Indexes support required lookup patterns.
- [ ] Data seed behavior is documented.
- [ ] Code is peer reviewed and merged.
