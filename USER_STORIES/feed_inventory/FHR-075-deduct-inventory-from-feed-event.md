# FHR-075: Deduct inventory from feed event

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-075` |
| Epic | Feed Inventory |
| Phase | Phase 2 — Domain Engines |
| Priority | Must have |
| Size | Small |
| Status | Backlog |
| Primary Actor | Farm Worker |

## User Story

**As a** authorized farm user,
**I want** to deduct inventory from feed event,
**so that** consume feed stock asynchronously.

## Description

Consume feed stock asynchronously.

## Acceptance Criteria

- [ ] A feed event creates exactly one ledger deduction.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [ ] Create Kafka consumer and idempotency handling.

- [ ] Add backend validation and authorization.
- [ ] Add React UI or API handling.
- [ ] Add unit and integration coverage.

## Dependencies

- **Prerequisite:** Issue daily feed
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
