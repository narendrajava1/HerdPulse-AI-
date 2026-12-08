# Local development stack

The root `docker-compose.yml` starts the complete Phase 1 local stack:

| Service | Image | Host URL | Health check |
|---|---|---|---|
| PostgreSQL 16 | `postgres:16-alpine` | `localhost:5432` | `pg_isready` |
| Redis 7 | `redis:7-alpine` | `localhost:6379` | `redis-cli ping` |
| Kafka-compatible broker | `redpandadata/redpanda:v24.2.18` | `localhost:9092` | `rpk cluster health` |
| Identity (OIDC) | `quay.io/keycloak/keycloak:26.0.7` | `http://localhost:8180` | TCP 8080 |
| API | `backend/Dockerfile` | `http://localhost:8080` | `/actuator/health` |
| Web | `nginx:1.27-alpine` | `http://localhost:3000` | `GET /` |

Every service declares a health check. The API waits for PostgreSQL, Redis,
Redpanda, and the identity service to become healthy before it starts, and the
web container waits for the API.

## Quick start

```bash
cp .env.example .env
docker compose up --build
```

All services start with one command. To stop them:

```bash
docker compose down
```

To remove local volumes as well:

```bash
docker compose down -v
```

## Service endpoints

- Web: <http://localhost:3000>
- API health: <http://localhost:8080/actuator/health>
- Identity realm: <http://localhost:8180/realms/herdpulse>
- Kafka bootstrap (host): `localhost:9092`
- Kafka bootstrap (containers): `redpanda:29092`
- Redis: `localhost:6379`
- PostgreSQL: `localhost:5432`

## Identity service

Cognito itself is an AWS-managed service and LocalStack's Cognito API requires a
paid license. The local stack therefore runs Keycloak, an OIDC-compatible
identity provider, and configures it to emit the same claims the backend reads
from Cognito:

- `tenant_id` — the tenant UUID (`custom:tenant_id` in Cognito is also accepted
  by `CognitoJwtTenantResolver`)
- `role` — one of `SUPER_ADMIN`, `FARM_OWNER`, `SHED_SUPERVISOR`,
  `VETERINARIAN`, `ACCOUNTANT`, `FARM_WORKER`

The realm definition lives in
`infra/local/keycloak/realm-herdpulse.json` and is imported at container start.
The API validates local JWTs against the realm JWKS instead of the issuer URL, so
tokens work whether the API runs inside Compose (`identity:8080`) or on the host
(`localhost:8180`).

The admin console is available at <http://localhost:8180/admin> with
`KEYCLOAK_ADMIN` / `KEYCLOAK_ADMIN_PASSWORD` from `.env` (defaults: `admin` /
`admin`).

### Local test identities

`infra/local/keycloak/realm-herdpulse.json` seeds one identity for every backend
role. All local test users share the password `HerdPulse123!` (`temporary` is
false, so no password reset is forced).

| Email | Role | Tenant |
|---|---|---|
| `superadmin@herdpulse.local` | `SUPER_ADMIN` | `11111111-1111-1111-1111-111111111111` |
| `owner@herdpulse.local` | `FARM_OWNER` | `11111111-1111-1111-1111-111111111111` |
| `shed.supervisor@herdpulse.local` | `SHED_SUPERVISOR` | `11111111-1111-1111-1111-111111111111` |
| `veterinarian@herdpulse.local` | `VETERINARIAN` | `11111111-1111-1111-1111-111111111111` |
| `accountant@herdpulse.local` | `ACCOUNTANT` | `11111111-1111-1111-1111-111111111111` |
| `worker@herdpulse.local` | `FARM_WORKER` | `11111111-1111-1111-1111-111111111111` |
| `other.tenant@herdpulse.local` | `FARM_OWNER` | `22222222-2222-2222-2222-222222222222` |

The last identity belongs to a second tenant and exists to exercise cross-tenant
rejection: send its JWT with `X-Tenant-ID` set to the first tenant and the API
returns `403`.

The realm import creates these users on the first container start. To reapply
them to an existing Keycloak volume, and to verify that every user can mint a JWT
with the expected `tenant_id` and `role` claims:

```bash
./scripts/local/seed-cognito-identities.sh
```

To print an access token for API calls:

```bash
./scripts/local/get-local-token.sh owner@herdpulse.local
```

The script requires `curl` and `jq`. Set `IDENTITY_URL` (default
`http://localhost:8180`) when the identity port is overridden.

## Running the API on the host

```bash
docker compose up -d postgres redis redpanda identity
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

The `local` Spring profile points at the host-published PostgreSQL and identity
JWKS endpoints.

## Notes

- No Maven dependency was added for Redis or Kafka: this story only starts the
  local services. Spring Data Redis / Spring Kafka integration arrives with the
  stories that consume them.
- The web container is a static placeholder because no product frontend exists in
  this repository yet. It proxies `/api/` and `/actuator/` to the API.
