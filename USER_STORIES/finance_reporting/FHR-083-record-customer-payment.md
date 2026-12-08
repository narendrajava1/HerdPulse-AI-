# FHR-083: Record customer payment

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-083` |
| Epic | Finance Reporting |
| Phase | Phase 3 — Dashboard and Finance |
| Priority | Should have |
| Size | Small |
| Status | Backlog |
| Primary Actor | Farm Owner |

## User Story

**As a** authorized farm user,
**I want** to record customer payment,
**so that** allocate a payment to an outstanding invoice.

## Description

Allocate a payment to an outstanding invoice.

## Acceptance Criteria

- [ ] Outstanding balance decreases correctly.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [ ] Create payment allocation ledger.

- [ ] Add backend validation and authorization.
- [ ] Add React UI or API handling.
- [ ] Add unit and integration coverage.

## Dependencies

- **Prerequisite:** Create customer record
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
