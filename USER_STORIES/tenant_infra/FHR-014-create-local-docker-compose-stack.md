# FHR-014: Create local Docker Compose stack

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-014` |
| Epic | Tenant Infra |
| Phase | Phase 1 — Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Farm Worker |

## User Story

**As a** authorized farm user,
**I want** to create local docker compose stack,
**so that** start core services with one Compose command.

## Description

Start core services with one Compose command.

## Acceptance Criteria

- [x] PostgreSQL, Redis, Kafka, API, and web start locally.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [x] Create compose files and health checks.

- [ ] Add backend validation and authorization (application-owned; no tenant endpoint is introduced by this infra story).
- [ ] Add React UI or API handling (not applicable; the repository has no frontend. A placeholder nginx web container proxies the API).
- [x] Add unit and integration coverage (Compose config validation and local stack smoke checks).

## Dependencies

- **Prerequisite:** Local development foundation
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

Extended the root `docker-compose.yml` into the full local stack: PostgreSQL 16,
Redis 7, Redpanda (Kafka-compatible), an OIDC identity service, the Spring Boot
API, and an nginx web container. Every service declares a health check, and
startup ordering is enforced with `depends_on` health conditions.

Added a multi-stage API image health probe (`curl` in the runtime image), a local
Spring profile that validates JWTs against the local identity JWKS, and a minimal
static web container that proxies `/api/` and `/actuator/` to the API. Documented
the stack in `LOCAL_DEVELOPMENT.md`.

Cognito is an AWS-managed service and LocalStack's Cognito API requires a paid
license, so the local identity service is Keycloak configured to emit the same
`tenant_id` and `role` claims the backend consumes. The realm is imported from
`infra/local/keycloak/realm-herdpulse.json`. Seeded role identities are delivered
by FHR-015.

No Maven dependency changed: this story starts infrastructure services only.
