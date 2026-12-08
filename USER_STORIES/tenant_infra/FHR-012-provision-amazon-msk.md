# FHR-012: Provision Amazon MSK

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-012` |
| Epic | Tenant Infra |
| Phase | Phase 1 — Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Farm Worker |

## User Story

**As a** authorized farm user,
**I want** to provision amazon msk,
**so that** create managed Kafka infrastructure.

## Description

Create managed Kafka infrastructure.

## Acceptance Criteria

- [ ] API and consumers can publish and consume tenant events.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [x] Create Amazon MSK module and security configuration.
- [x] Configure three brokers across three private subnets.
- [x] Configure TLS, AWS IAM authentication, KMS encryption, and broker logs.
- [x] Export TLS and IAM bootstrap broker outputs.
- [ ] Add backend validation and authorization (tenant event authorization remains application-owned).
- [ ] Add React UI or API handling (not applicable to messaging infrastructure).
- [x] Add Terraform plan coverage for broker count and encryption.

## Dependencies

- **Prerequisite:** Reusable Terraform modules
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

Added a private Amazon MSK module with three configurable broker nodes, TLS and AWS IAM authentication, KMS at-rest encryption, in-cluster and client TLS, public-access disablement, ECS-only broker ingress, CloudWatch broker logs, and TLS/IAM bootstrap broker outputs.
