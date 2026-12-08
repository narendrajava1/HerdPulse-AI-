# FHR-008: Create reusable Terraform modules

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-008` |
| Epic | Tenant Infra |
| Phase | Phase 1 — Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Super Admin |

## User Story

**As a** Super Admin,
**I want** to create reusable terraform modules,
**so that** split AWS infrastructure into reusable modules.

## Description

Split AWS infrastructure into reusable modules.

## Acceptance Criteria

- [ ] Each environment composes modules with explicit inputs.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [x] Create reusable module directories and input validation.
- [x] Add an environment root that composes the network module with explicit inputs.
- [ ] Add backend validation and authorization (AWS account controls handled outside this module).
- [ ] Add React UI or API handling (not applicable to infrastructure composition).
- [x] Add Terraform plan coverage for the three-AZ network module.

## Dependencies

- **Prerequisite:** Create remote Terraform state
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

Added a reusable network module with typed inputs, validation, three public subnets, three private subnets, DNS-enabled VPC settings, routing, and an optional NAT gateway. Updated the development environment root to compose the module explicitly and expose network IDs for downstream ECS, database, cache, and messaging modules.
