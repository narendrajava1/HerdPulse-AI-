# FHR-011: Provision Redis

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-011` |
| Epic | Tenant Infra |
| Phase | Phase 1 — Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Farm Worker |

## User Story

**As a** authorized farm user,
**I want** to provision redis,
**so that** create a tenant-key-ready Redis cluster.

## Description

Create a tenant-key-ready Redis cluster.

## Acceptance Criteria

- [ ] API can cache and evict tenant-specific values.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [x] Create ElastiCache Redis module.
- [x] Add ECS security-group ingress on port 6379.
- [x] Configure private subnets, authentication, encryption, failover, and snapshots.
- [x] Export primary, reader, secret, and security-group outputs.
- [ ] Add backend validation and authorization (tenant-key isolation remains application-owned).
- [ ] Add React UI or API handling (not applicable to cache infrastructure).
- [x] Add Terraform plan coverage for Redis security settings.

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

Added a private ElastiCache Redis 7 replication-group module with ECS-only ingress on port 6379, private subnet placement, auth-token protection, at-rest and in-transit encryption, automatic failover, Multi-AZ clusters, snapshots, and a Secrets Manager secret containing the auth token and endpoints.
