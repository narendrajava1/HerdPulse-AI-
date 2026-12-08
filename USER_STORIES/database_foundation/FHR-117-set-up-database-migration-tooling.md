# FHR-117: Set up Flyway database migration tooling

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-117` |
| Epic | Database Foundation |
| Phase | Phase 1 — Multi-Tenant Database Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Platform Engineer |

## User Story

**As a** platform engineer,
**I want** to set up Flyway migration tooling,
**so that** versioned, auditable PostgreSQL migrations run consistently across local and AWS environments.

## Description

Configure Flyway for PostgreSQL migrations in all environments.

## Database Design Details

| Item | Description |
|---|---|
| Database Area | `Flyway migration infrastructure` |
| Purpose | Provides versioned, auditable PostgreSQL schema changes and checksum validation. |
| Why Required | Configure Flyway for PostgreSQL migrations in all environments. |
| Key Data | `flyway_schema_history` |
| Tenant Isolation | Apply `tenant_id` and RLS wherever tenant-owned data is included; retain no cross-tenant rows. |
| Change Strategy | Use an immutable Flyway migration or operational database change and validate it in PostgreSQL 16. |

## Acceptance Criteria

- [x] A Flyway versioned migration runs repeatably and can be reproduced.
- [x] Tenant-owned tables are protected with tenant context and RLS policies.
- [x] Database changes are versioned and repeatable in a fresh environment.
- [x] Invalid or conflicting records are rejected or safely handled.
- [x] The Flyway migration and entity mapping have automated test coverage.

## Implementation Tasks

- [x] Configure Flyway with PostgreSQL and local migration bootstrap
- [x] Configure Flyway migration locations and checksum validation
- [x] Configure Hibernate validation mode instead of schema creation
- [x] Add foreign-key and index constraints
- [x] Add Hibernate tenant and tenant-settings entity/repository mappings
- [x] Add Docker Compose PostgreSQL bootstrap
- [x] Verify PostgreSQL RLS behavior
- [x] Add unit or integration test coverage

## Implementation Summary

- Added a Spring Boot 3 API module with Java 21, Hibernate, PostgreSQL, and Flyway.
- Added `V1__create_tenant_foundation.sql` for tenants, tenant settings, indexes, application role, and RLS policies.
- Added Hibernate `Tenant` and `TenantSettings` entities and repositories.
- Added `docker-compose.yml` for local PostgreSQL startup.
- Added Testcontainers integration coverage for migration application and cross-tenant isolation.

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
