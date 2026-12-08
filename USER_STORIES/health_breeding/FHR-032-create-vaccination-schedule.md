# FHR-032: Create vaccination schedule

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-032` |
| Epic | Health Breeding |
| Phase | Phase 2 — Domain Engines |
| Priority | Must have |
| Size | Small |
| Status | Backlog |
| Primary Actor | Farm Worker |

## User Story

**As a** authorized farm user,
**I want** to create vaccination schedule,
**so that** plan the next vaccination date.

## Description

Plan the next vaccination date.

## Acceptance Criteria

- [ ] The system calculates and displays the due date.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [ ] Add schedule entity and due-date logic.

- [ ] Add backend validation and authorization.
- [ ] Add React UI or API handling.
- [ ] Add unit and integration coverage.

## Dependencies

- **Prerequisite:** Record vaccination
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
