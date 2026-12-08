# FHR-002: Resolve tenant from Cognito JWT

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-002` |
| Epic | Tenant Infra |
| Phase | Phase 1 — Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Super Admin |

## User Story

**As a** Super Admin,
**I want** to resolve tenant from cognito jwt,
**so that** derive the tenant context from a verified Cognito JWT.

## Description

Derive the tenant context from a verified Cognito JWT.

## Acceptance Criteria

- [x] Requests with a valid tenant claim execute for that tenant.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [x] Configure resource server
- [x] Extract tenant_id claims
- [x] Validate UUID tenant claim format.

- [ ] Add backend validation and authorization.
- [ ] Add React UI or API handling.
- [ ] Add unit and integration coverage.

## Implementation Summary

- Adds Spring Security OAuth2 resource-server dependencies.
- Configures Cognito JWT issuer verification through Spring Boot properties.
- Adds `CognitoJwtTenantResolver` for top-level `tenant_id` and fallback `custom:tenant_id` claims.
- Updates `TenantContextFilter` to derive tenant context from authenticated JWTs.
- Retains `X-Tenant-ID` only as a development/header fallback; JWT context remains preferred.
- Adds UUID tenant claim unit coverage.
- No new Maven dependency is required beyond Spring Security resource-server starters.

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
