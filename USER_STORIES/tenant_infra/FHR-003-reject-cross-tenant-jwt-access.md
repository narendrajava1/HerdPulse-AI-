# FHR-003: Reject cross-tenant JWT access

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-003` |
| Epic | Tenant Infra |
| Phase | Phase 1 — Foundation |
| Priority | Must have |
| Size | Small |
| Status | Backlog |
| Primary Actor | Super Admin |

## User Story

**As a** Super Admin,
**I want** to reject cross-tenant jwt access,
**so that** prevent a user with Tenant A access from reading Tenant B.

## Description

Prevent a user with Tenant A access from reading Tenant B.

## Acceptance Criteria

- [ ] Cross-tenant requests return 403.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [ ] Add tenant membership and mismatch checks.

- [ ] Add backend validation and authorization.
- [ ] Add React UI or API handling.
- [ ] Add unit and integration coverage.

## Dependencies

- **Prerequisite:** Resolve tenant from Cognito JWT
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
