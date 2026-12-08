# FHR-007: Create remote Terraform state

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-007` |
| Epic | Tenant Infra |
| Phase | Phase 1 — Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Super Admin |

## User Story

**As a** Super Admin,
**I want** to create remote terraform state,
**so that** create encrypted S3 state and DynamoDB locking.

## Description

Create encrypted S3 state and DynamoDB locking.

## Acceptance Criteria

- [ ] Concurrent applies are locked and state is encrypted.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [x] Create bootstrap Terraform module.
- [x] Add encrypted S3 state bucket and backend configuration.
- [x] Add DynamoDB state locking and KMS encryption.
- [ ] Add backend validation and authorization (AWS account controls handled outside this module).
- [ ] Add React UI or API handling (not applicable to infrastructure provisioning).
- [x] Add Terraform plan tests and security assertions.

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

## Implementation Summary

Added a reusable remote-state bootstrap module with a versioned, KMS-encrypted S3 bucket, public access blocks, a KMS key with rotation, and an encrypted DynamoDB state lock table. Added a dev backend configuration template for S3 state storage and locking, plus Terraform test assertions for bucket encryption, versioning, public access controls, KMS rotation, and lock-table configuration.
