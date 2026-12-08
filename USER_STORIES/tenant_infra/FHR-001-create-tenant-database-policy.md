# FHR-001: Create tenant database policy

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-001` |
| Epic | Tenant Infra |
| Phase | Phase 1 — Foundation |
| Priority | Must have |
| Size | Small |
| Status | Backlog |
| Primary Actor | Super Admin |

## User Story

**As a** Super Admin,
**I want** to create tenant database policy,
**so that** store tenant_id on every tenant-owned database table.

## Description

Store tenant_id on every tenant-owned database table.

## Acceptance Criteria

- [ ] A farm owner creates and uses data only in their tenant.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [ ] Add tenant_id migration
- [ ] configure indexes
- [ ] add RLS policy.

- [ ] Add backend validation and authorization.
- [ ] Add React UI or API handling.
- [ ] Add unit and integration coverage.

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
