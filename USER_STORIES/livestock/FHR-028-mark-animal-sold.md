# FHR-028: Mark animal sold

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-028` |
| Epic | Livestock |
| Phase | Phase 1/2 — Core Livestock |
| Priority | Must have |
| Size | Small |
| Status | Backlog |
| Primary Actor | Farm Worker |

## User Story

**As a** authorized farm user,
**I want** to mark animal sold,
**so that** record a sale and close the animal active status.

## Description

Record a sale and close the animal active status.

## Acceptance Criteria

- [ ] Herd count decreases exactly once.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [ ] Add sale status transition and audit rule.

- [ ] Add backend validation and authorization.
- [ ] Add React UI or API handling.
- [ ] Add unit and integration coverage.

## Dependencies

- **Prerequisite:** Create animal record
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
