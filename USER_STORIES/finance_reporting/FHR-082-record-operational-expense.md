# FHR-082: Record operational expense

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-082` |
| Epic | Finance Reporting |
| Phase | Phase 3 — Dashboard and Finance |
| Priority | Should have |
| Size | Small |
| Status | Backlog |
| Primary Actor | Farm Owner |

## User Story

**As a** authorized farm user,
**I want** to record operational expense,
**so that** capture labor, utility, medical, or transport expense.

## Description

Capture labor, utility, medical, or transport expense.

## Acceptance Criteria

- [ ] Expense contributes to P&L.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [ ] Create expense entity and form.

- [ ] Add backend validation and authorization.
- [ ] Add React UI or API handling.
- [ ] Add unit and integration coverage.

## Dependencies

- **Prerequisite:** Finance schema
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
