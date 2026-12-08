# FHR-040: Send due-date alert

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-040` |
| Epic | Health Breeding |
| Phase | Phase 2 — Domain Engines |
| Priority | Must have |
| Size | Small |
| Status | Backlog |
| Primary Actor | Farm Worker |

## User Story

**As a** authorized farm user,
**I want** to send due-date alert,
**so that** generate an alert before delivery.

## Description

Generate an alert before delivery.

## Acceptance Criteria

- [ ] Supervisor receives a timely notification.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [ ] Publish and consume health alert event.

- [ ] Add backend validation and authorization.
- [ ] Add React UI or API handling.
- [ ] Add unit and integration coverage.

## Dependencies

- **Prerequisite:** Calculate calving or kidding due date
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
