# FHR-001: Create tenant database policy

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-001` |
| Epic | Tenant Infra |
| Phase | Phase 1 — Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Super Admin |

## User Story

**As a** Super Admin,
**I want** to create tenant database policy,
**so that** store tenant_id on every tenant-owned database table.

## Description

Store tenant_id on every tenant-owned database table.

## Acceptance Criteria

- [x] A farm owner creates and uses data only in their tenant.

- [x] The operation is restricted to the current authenticated tenant.
- [x] Invalid tenant headers return HTTP 400.
- [x] Tenant context is cleared after each request.

## Implementation Tasks

- [x] Add tenant_id database enforcement migration
- [x] Configure tenant indexes and RLS policies
- [x] Add backend TenantContext and tenant-header filter
- [x] Add tenant policy health database function
- [x] Add unit and integration coverage

## Implementation Summary

- Adds Flyway V51 tenant database policy enforcement.
- Makes every existing tenant_id column NOT NULL.
- Re-enforces RLS and tenant policies across tenant-owned tables.
- Adds `herdpulse_tenant_policy_health()` for migration verification.
- Adds `TenantContext` for request-scoped tenant identity.
- Adds `TenantContextFilter` for `X-Tenant-ID` UUID validation and context cleanup.
- No new Maven dependency is required.

## Dependencies

- **Prerequisite:** Database foundation
- **Related implementation plan:** `../../FEAHERD000IMPLEMENTATION_PLAN.md` relative to repository root.

## API or Data Considerations

- Respect `tenant_id` isolation in database queries and Kafka/S3 artifacts.
- Enforce authorization before mutation or retrieval.
- Use an idempotency key for operations that can be retried.

## Definition of Done

- [ ] Code is peer reviewed and merged.
- [ ] Acceptance criteria pass.
- [ ] Automated tests pass.
- [ ] Tenant isolation is verified.
- [ ] Audit behavior and error handling are verified.
- [ ] UI is responsive and accessible where applicable.
