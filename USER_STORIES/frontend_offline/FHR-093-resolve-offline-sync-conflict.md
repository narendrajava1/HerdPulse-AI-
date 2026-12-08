# FHR-093: Resolve offline sync conflict

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-093` |
| Epic | Frontend Offline |
| Phase | Phase 3 — Dashboard and Offline |
| Priority | Must have |
| Size | Small |
| Status | Backlog |
| Primary Actor | Farm Worker |

## User Story

**As a** authorized farm user,
**I want** to resolve offline sync conflict,
**so that** let users or rules resolve conflicting records.

## Description

Let users or rules resolve conflicting records.

## Acceptance Criteria

- [ ] No data is silently overwritten.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [ ] Create conflict entity and UI.

- [ ] Add backend validation and authorization.
- [ ] Add React UI or API handling.
- [ ] Add unit and integration coverage.

## Dependencies

- **Prerequisite:** Sync queued events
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
