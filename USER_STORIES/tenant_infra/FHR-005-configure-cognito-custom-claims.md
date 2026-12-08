# FHR-005: Configure Cognito custom claims

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-005` |
| Epic | Tenant Infra |
| Phase | Phase 1 — Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Farm Owner |

## User Story

**As a** Farm Owner,
**I want** to configure cognito custom claims,
**so that** store tenant and role metadata in Cognito attributes.

## Description

Store tenant and role metadata in Cognito attributes.

## Acceptance Criteria

- [x] Tokens expose tenant_id and role after authentication.

- [x] The operation is restricted to the current authenticated tenant.
- [x] Missing tenant or role attributes are ignored safely.
- [x] Successful token claims are emitted for ID and access tokens.

## Implementation Tasks

- [x] Add custom attributes and pre-token trigger.

- [x] Add backend custom-claim expectations.
- [ ] Add React claim handling.
- [x] Add unit and Terraform coverage.

## Implementation Summary

- Adds IAM role and Python pre-token-generation Lambda.
- Adds Cognito custom claims for `tenant_id` and `role` to ID and access tokens.
- Connects the Lambda trigger to the Cognito User Pool.
- Adds Lambda unit assertions and Terraform module test coverage.
- No Maven/POM dependency is required.

## Dependencies

- **Prerequisite:** Configure Cognito user pool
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
