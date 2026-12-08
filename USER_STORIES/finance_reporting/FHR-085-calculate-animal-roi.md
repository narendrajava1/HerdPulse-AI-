# FHR-085: Calculate animal ROI

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-085` |
| Epic | Finance Reporting |
| Phase | Phase 3 — Dashboard and Finance |
| Priority | Should have |
| Size | Small |
| Status | Backlog |
| Primary Actor | Farm Owner |

## User Story

**As a** authorized farm user,
**I want** to calculate animal roi,
**so that** calculate revenue and cost attributable to an animal or batch.

## Description

Calculate revenue and cost attributable to an animal or batch.

## Acceptance Criteria

- [ ] ROI report ranks top-performing animals.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [ ] Create cost allocation and ROI query.

- [ ] Add backend validation and authorization.
- [ ] Add React UI or API handling.
- [ ] Add unit and integration coverage.

## Dependencies

- **Prerequisite:** Create P&L summary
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
