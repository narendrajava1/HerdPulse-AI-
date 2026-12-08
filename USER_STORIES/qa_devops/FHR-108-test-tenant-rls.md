# FHR-108: Test tenant RLS

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-108` |
| Epic | Qa Devops |
| Phase | Phase 5 — Launch |
| Priority | Must have |
| Size | Small |
| Status | Backlog |
| Primary Actor | Super Admin |

## User Story

**As a** Super Admin,
**I want** to test tenant rls,
**so that** run database and API isolation tests.

## Description

Run database and API isolation tests.

## Acceptance Criteria

- [ ] Cross-tenant reads and writes fail.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [ ] Create Tenant A/B test fixtures.

- [ ] Add backend validation and authorization.
- [ ] Add React UI or API handling.
- [ ] Add unit and integration coverage.

## Dependencies

- **Prerequisite:** Tenant RLS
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
