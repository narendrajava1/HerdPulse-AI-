# FHR-004: Configure Cognito user pool

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-004` |
| Epic | Tenant Infra |
| Phase | Phase 1 — Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Farm Owner |

## User Story

**As a** Farm Owner,
**I want** to configure cognito user pool,
**so that** provision one Cognito user pool with web and PWA app clients.

## Description

Provision one Cognito user pool with web and PWA app clients.

## Acceptance Criteria

- [x] Terraform creates separate web and PWA clients and exports pool/client settings.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [x] Create Cognito Terraform module and app clients.

- [ ] Add backend validation and authorization.
- [ ] Add React UI or API handling.
- [ ] Add unit and integration coverage.

## Implementation Summary

- Adds a reusable Terraform Cognito module.
- Creates one Cognito User Pool per environment.
- Adds separate web and PWA OAuth app clients.
- Adds email, tenant_id, and role-compatible user configuration.
- Exports user pool ID, issuer URL, web client ID, PWA client ID, and app client map.
- Adds dev environment Terraform composition.
- No Maven/POM dependency is required.

## Dependencies

- **Prerequisite:** Terraform foundation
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
