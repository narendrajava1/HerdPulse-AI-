# FHR-010: Provision RDS PostgreSQL

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-010` |
| Epic | Tenant Infra |
| Phase | Phase 1 — Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Farm Worker |

## User Story

**As a** authorized farm user,
**I want** to provision rds postgresql,
**so that** create isolated PostgreSQL infrastructure.

## Description

Create isolated PostgreSQL infrastructure.

## Acceptance Criteria

- [ ] RDS is private, encrypted, backed up, and reachable from ECS.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [x] Create RDS PostgreSQL Terraform module.
- [x] Add PostgreSQL credentials to Secrets Manager.
- [x] Configure private subnet placement and ECS security-group ingress.
- [x] Configure encryption, Multi-AZ, backups, PITR, and CloudWatch exports.
- [ ] Add backend validation and authorization (Spring application authorization remains application-owned).
- [ ] Add React UI or API handling (not applicable to database infrastructure).
- [x] Add Terraform plan coverage for PostgreSQL 16 and recovery settings.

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

Added a reusable RDS PostgreSQL 16 module with private placement, ECS-only security-group ingress, gp3 storage encryption, optional customer-managed KMS support, Multi-AZ deployment, 7-day automated backup retention, PITR through RDS backups, CloudWatch log exports, Performance Insights, TLS enforcement, deletion protection, and a generated credentials secret in Secrets Manager.
