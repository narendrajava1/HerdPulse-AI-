# FHR-013: Provision S3 document storage

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-013` |
| Epic | Tenant Infra |
| Phase | Phase 1 — Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Farm Worker |

## User Story

**As a** authorized farm user,
**I want** to provision s3 document storage,
**so that** create private tenant-partitioned S3 storage.

## Description

Create private tenant-partitioned S3 storage.

## Acceptance Criteria

- [ ] Objects are stored beneath the tenant ID and require signed URLs.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [x] Create S3 document bucket and encryption module.
- [x] Add KMS, versioning, public-access blocking, lifecycle, and bucket policy controls.
- [x] Add tenant-partition key design and ECS IAM/presigned-URL permissions.
- [ ] Add backend validation and authorization (tenant claim validation remains application-owned).
- [ ] Add React UI or API handling (no frontend was invented; API can implement signed URLs).
- [x] Add Terraform plan coverage for encryption, versioning, lifecycle, and public access.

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

Added a private tenant-document S3 module with KMS encryption and key rotation, versioning, complete public-access blocking, owner-enforced object ownership, HTTPS/upload encryption policies, lifecycle transitions to STANDARD_IA and Glacier, noncurrent-version expiration, optional ECS task-role object permissions, and tenant key outputs. Presigned upload/download URLs must derive `tenants/<verified-tenant-id>/documents/<object-id>` from authenticated tenant claims rather than client-controlled prefixes.
