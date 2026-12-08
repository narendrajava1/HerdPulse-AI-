# FHR-051: Configure customer milk tier

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-051` |
| Epic | Milk |
| Phase | Phase 2 — Domain Engines |
| Priority | Must have |
| Size | Small |
| Status | Backlog |
| Primary Actor | Farm Owner |

## User Story

**As a** Farm Owner,
**I want** to configure customer milk tier,
**so that** set wholesale versus retail rates.

## Description

Set wholesale versus retail rates.

## Acceptance Criteria

- [ ] Customer type selects the correct tier.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [ ] Create customer-tier configuration.

- [ ] Add backend validation and authorization.
- [ ] Add React UI or API handling.
- [ ] Add unit and integration coverage.

## Dependencies

- **Prerequisite:** Configure cow milk base rate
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
