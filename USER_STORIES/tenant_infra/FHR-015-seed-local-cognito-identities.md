# FHR-015: Seed local Cognito identities

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-015` |
| Epic | Tenant Infra |
| Phase | Phase 1 — Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Farm Worker |

## User Story

**As a** authorized farm user,
**I want** to seed local cognito identities,
**so that** provide test users for every role in local mode.

## Description

Provide test users for every role in local mode.

## Acceptance Criteria

- [x] Local test users can obtain JWTs and tenant context.

- [x] The operation is restricted to the current authenticated tenant (verified: a JWT tenant plus a mismatched `X-Tenant-ID` returns `403`).
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [x] Create local identity initialization script.

- [x] Add backend validation and authorization (the API validates local JWTs by JWK set and the tenant filter rejects missing or mismatched tenant claims).
- [ ] Add React UI or API handling (not applicable; no frontend product code exists. The token helper covers local API calls).
- [x] Add unit and integration coverage.

## Dependencies

- **Prerequisite:** Create local Docker Compose stack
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

Added seven local test identities to
`infra/local/keycloak/realm-herdpulse.json`: one for every backend `RoleCode`
plus a second-tenant `FARM_OWNER` used for cross-tenant rejection checks. Each
identity carries `tenant_id` and `role` user attributes that the realm clients
map to the same claims Cognito emits.

Added `scripts/local/seed-cognito-identities.sh`, which idempotently reapplies
the realm users through the Keycloak admin API and verifies that each identity
can obtain a JWT containing the expected `tenant_id` and `role` claims. Added
`scripts/local/get-local-token.sh` for printing an access token, and extended the
local smoke test to seed and verify the identities.

The FHR-014 `local` profile validates local JWTs by JWK set, so these tokens
work whether the issuer host is `localhost:8180` or `identity:8080`. Unit
coverage in
`infra/local/keycloak/identity_seed_test.py` validates the realm clients, PKCE
configuration, claim mappers, and every seeded identity.

No Maven dependency changed. The identity provider is an OIDC-compatible local
service (Keycloak) because LocalStack's Cognito API requires a paid license; the
token contract consumed by the backend is unchanged.
