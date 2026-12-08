# FHR-087: Create tenant dashboard

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-087` |
| Epic | Frontend Offline |
| Phase | Phase 3 — Dashboard and Offline |
| Priority | Must have |
| Size | Small |
| Status | Backlog |
| Primary Actor | Super Admin |

## User Story

**As a** Super Admin,
**I want** to create tenant dashboard,
**so that** show tenant KPIs and notifications.

## Description

Show tenant KPIs and notifications.

## Acceptance Criteria

- [ ] Owner sees active animals, yields, stock alerts, and revenue.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [ ] Create dashboard API and React layout.

- [ ] Add backend validation and authorization.
- [ ] Add React UI or API handling.
- [ ] Add unit and integration coverage.

## Dependencies

- **Prerequisite:** React foundation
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
