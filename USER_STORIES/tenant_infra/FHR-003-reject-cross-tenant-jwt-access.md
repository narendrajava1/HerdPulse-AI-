# FHR-003: Reject cross-tenant JWT access

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-003` |
| Epic | Tenant Infra |
| Phase | Phase 1 — Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Super Admin |

## User Story

**As a** Super Admin,
**I want** to reject cross-tenant jwt access,
**so that** prevent a user with Tenant A access from reading Tenant B.

## Description

Prevent a user with Tenant A access from reading Tenant B.

## Acceptance Criteria

- [x] Cross-tenant requests return 403.

- [x] The operation is restricted to the current authenticated tenant.
- [x] Invalid tenant claims and headers return clear 400/403 errors.
- [x] Cross-tenant attempts raise a dedicated exception.

## Implementation Tasks

- [x] Add tenant mismatch checks.

- [x] Add backend tenant access guard.
- [ ] Add React API handling.
- [x] Add unit and integration coverage.

## Implementation Summary

- Adds `TenantAccessGuard` for JWT/requested tenant comparison.
- Adds `CrossTenantAccessException` for auditably identifiable cross-tenant attempts.
- Updates `TenantContextFilter` to reject missing tenant claims and mismatched `X-Tenant-ID` headers with 403.
- Keeps malformed tenant header handling as 400.
- No Maven/POM dependency is required.

## Dependencies

- **Prerequisite:** Resolve tenant from Cognito JWT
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
