# FHR-002: Resolve tenant from Cognito JWT

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-002` |
| Epic | Tenant Infra |
| Phase | Phase 1 — Foundation |
| Priority | Must have |
| Size | Small |
| Status | Backlog |
| Primary Actor | Super Admin |

## User Story

**As a** Super Admin,
**I want** to resolve tenant from cognito jwt,
**so that** derive the tenant context from a verified Cognito JWT.

## Description

Derive the tenant context from a verified Cognito JWT.

## Acceptance Criteria

- [ ] Requests with a valid tenant claim execute for that tenant.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [ ] Configure resource server
- [ ] extract claims
- [ ] validate membership.

- [ ] Add backend validation and authorization.
- [ ] Add React UI or API handling.
- [ ] Add unit and integration coverage.

## Dependencies

- **Prerequisite:** Cognito setup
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
