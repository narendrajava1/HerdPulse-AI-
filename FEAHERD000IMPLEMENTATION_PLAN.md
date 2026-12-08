# HerdPulse AI — Full SaaS Implementation Plan

## 1. Product Goals

Build a multi-tenant livestock management SaaS for:

- Goats, sheep, cows, and buffaloes
- Milk, meat, feed, inventory, and financial operations
- Configurable pricing and measurement rules
- Offline farm-worker data entry
- Predictive AI insights
- Secure farm isolation across AWS infrastructure

### Roles

- Super Admin
- Tenant/Farm Owner
- Shed Supervisor
- Veterinarian
- Accountant
- Farm Worker
- Customer read-only or portal role, if enabled

---

## 2. Target Architecture

```text
React PWA / Admin Dashboard
            │
Amazon Cognito (OIDC/JWT)
            │
      API Gateway / ALB
            │
Spring Boot REST APIs
  ├── Tenant resolution
  ├── JWT authorization
  ├── Redis caching
  ├── PostgreSQL persistence
  └── Kafka producers
            │
PostgreSQL / RLS ─── Redis
      │                │
  Kafka/MSK ───────── AI Service
      │
AWS S3 / CloudFront
```

### AWS Components

| Component | AWS Service |
|---|---|
| DNS | Route 53 wildcard domains |
| TLS/CDN | CloudFront, ACM |
| Backend | ECS Fargate |
| Database | RDS PostgreSQL Multi-AZ |
| Cache | ElastiCache Redis |
| Events | Amazon MSK |
| Files | S3 |
| Authentication | Amazon Cognito User Pools and managed OIDC/JWT access |
| Infrastructure provisioning | Terraform modules with a versioned remote state backend |
| Secrets | Secrets Manager |
| Monitoring | CloudWatch, OpenSearch optional |
| Backups | RDS snapshots and S3 lifecycle rules |
| CI/CD | GitHub Actions |

### Cognito Authentication Model

Use one Cognito User Pool for tenant users and separate app clients for web and mobile/PWA clients.

Cognito custom attributes must include:

```text
custom:tenant_id
custom:role
custom:active_tenant_ids
custom:user_status
```

The JWT must be verified for:

- Issuer (`iss`)
- Signature and JWKS (`kid`)
- Audience or app client (`aud`/`client_id`)
- Token expiration and not-before time
- Cognito user status
- Tenant membership

Spring Security must use Cognito's hosted UI or token endpoints for login and expose only JWT-based APIs. Cognito groups may represent role templates, but tenant authorization must always be validated against the application user-tenant mapping. `tenant_id` must never be accepted solely as an unauthenticated request parameter.

Recommended Cognito configuration:

- SRP and managed-login authentication for web/mobile
- OAuth 2.0 Authorization Code + PKCE
- Separate app clients for React and mobile/PWA
- Refresh-token rotation enabled where supported
- MFA optional for supervisors and mandatory for owners/admin roles
- Strong temporary passwords disabled for production enrollment
- Pre-token-generation Lambda to add tenant claims or role metadata when required
- Post-confirmation Lambda to create the application user mapping
- Cognito advanced security mode enabled
- SES for verification and recovery email delivery
- Custom domain for authentication URLs

Do not store raw passwords in PostgreSQL or application services.

### Terraform and Remote State

Infrastructure must be provisioned through reusable Terraform modules. The repository layout should be:

```text
infra/
  modules/
    cognito/
    networking/
    rds/
    redis/
    msk/
    ecs/
    s3/
    route53/
    monitoring/
    secrets/
  environments/
    dev/
    staging/
    prod/
  bootstrap/
    remote-state/
  locals/
```

Terraform modules must accept explicit inputs rather than reading environment-specific data internally.

The Cognito module must create:

- User pool
- Web app client
- Mobile/PWA app client
- Domain or custom domain
- Password policy
- MFA configuration
- User attributes and schema
- Optional Lambda triggers
- SES sender configuration
- Cognito domain DNS and certificate dependencies
- Application outputs for issuer URL, pool ID, client IDs, hosted UI URL, and JWKS URL

Infrastructure modules must include:

- Remote state in an S3 bucket
- State locking with DynamoDB
- State encryption with KMS
- Bucket versioning and public access blocking
- Workspace or environment isolation
- Deployment tags
- Terraform variable validation
- Read-only plan artifacts in CI
- GitHub Actions OIDC role assumption
- Explicit AWS account and region guards

Example backend:

```hcl
terraform {
  backend "s3" {
    bucket         = "herdpulse-terraform-state-prod"
    key            = "prod/infra.tfstate"
    region         = "ap-south-1"
    encrypt        = true
    kms_key_id     = "alias/herdpulse-terraform-state"
    dynamodb_table = "herdpulse-terraform-lock"
  }
}
```

The bootstrap module creates the remote state bucket and lock table before environment modules are initialized. State must never be committed to Git or local storage in production workflows.

CI/CD must run:

```text
terraform fmt -check
terraform validate
terraform plan
terraform apply (approved environments only)
```

---

## 3. Core Tenant Isolation

Every database table includes:

```sql
tenant_id UUID NOT NULL
```

Add PostgreSQL RLS:

```sql
ALTER TABLE animal ENABLE ROW LEVEL SECURITY;

CREATE POLICY tenant_isolation ON animal
USING (tenant_id = current_setting('app.tenant_id')::uuid);
```

Hibernate should use `@TenantId` and tenant-aware entity discovery. The JWT filter must:

1. Validate the token.
2. Resolve tenant from JWT, subdomain, or tenant header.
3. Verify the user belongs to that tenant.
4. Set the Hibernate tenant ID.
5. Set the PostgreSQL session tenant ID.
6. Reject missing or mismatched tenant context.

Every Redis key:

```text
tenant:{tenantId}:{domain}:{identifier}
```

Every Kafka event:

```json
{
  "tenantId": "uuid",
  "eventId": "uuid",
  "eventType": "FEED_CONSUMED",
  "occurredAt": "timestamp",
  "payload": {}
}
```

S3 keys:

```text
s3://herdpulse/{tenantId}/animals/{animalId}/{filename}
s3://herdpulse/{tenantId}/invoices/{invoiceId}.pdf
```

---

## 4. Database Foundation

### Migration Strategy

Use **Flyway** for all PostgreSQL schema migrations. Flyway is selected because the stack is PostgreSQL-specific, SQL-first migrations are easier to review and audit, and Spring Boot provides native migration startup and validation.

Migration location:

```text
src/main/resources/db/migration/
  V1__create_tenant_and_identity_tables.sql
  V2__create_livestock_tables.sql
  V3__create_milk_and_meat_tables.sql
  V4__create_feed_and_inventory_tables.sql
  V5__create_finance_tables.sql
  V6__create_rls_policies.sql
  R__seed_local_reference_data.sql
```

Rules:

- Versioned migrations use `V<version>__<description>.sql` and are immutable after deployment.
- Repeatable migrations use `R__<description>.sql` for controlled reference data or views.
- Hibernate must use validation-only mode in production; it must not create or update schema.
- Flyway validates checksums before application startup.
- Migrations must include tenant IDs, foreign keys, RLS policies, and indexes as separate reviewable changes.
- Destructive migrations require an explicit production rollback and backup plan.
- Migrations run before application traffic; failed migrations must stop startup.
- Local PostgreSQL and RDS PostgreSQL use the same migration files and Spring profile configuration.

### Core Tables

- tenants
- tenant_settings
- subscription_plans
- users
- roles
- permissions
- sheds
- animal_batches
- animals
- animal_lineage
- weight_records
- health_records
- vaccinations
- breeding_records
- pregnancy_records
- milk_collection_sessions
- milk_entries
- milk_deliveries
- milk_invoices
- meat_sales
- feed_formulations
- feed_ingredients
- feed_distribution
- inventory_categories
- inventory_items
- inventory_batches
- inventory_transactions
- stock_movements
- suppliers
- purchase_orders
- purchase_invoices
- customers
- payment_transactions
- audit_logs
- notifications
- ai_predictions
- sync_events
- sync_conflicts

### Multi-Tenant Configuration

Use tenant-owned JSONB fields for:

- Currency and tax configuration
- Branding
- Milk rate formulas
- Meat rates
- Inventory units
- Feed units
- Holidays and seasonal overrides
- Notification preferences
- Regional numbering formats
- Feature/subscription entitlements

Do not use JSONB for relationships that require strict integrity, indexing, reporting, or frequent updates.

---

## 5. Domain Modules

### 5.1 Livestock

Implement:

- Individual ear-tag/RFID registration
- Batch and flock registration
- Breed, species, sex, birth/acquisition date
- Weight history
- Sire/dam lineage
- Acquisition cost
- Sale/death/transfer status
- Shed/group assignment
- Animal photos and documents
- Automatic herd-count updates

Provide lineage graph endpoints and React Flow graph models.

### 5.2 Health and Breeding

- Vaccination schedules
- Deworming schedules
- Disease logs
- Heat observations
- AI/mating records
- Pregnancy status
- Calving/kidding due dates
- Vet visit records
- Health alerts
- Tenant-configurable reminder windows

### 5.3 Milk Production

Support:

- Morning/evening sessions
- Per-animal or batch/shed entry
- Cow, buffalo, goat yields
- Fat percentage
- SNF percentage
- Customer type
- Wholesale/retail pricing
- Optional quality adjustments
- Partial or bulk data entry
- Automatic invoice totals
- Payments and balances

Design the rate engine as versioned rules:

```text
Species
  + Fat/SNF range
  + Customer tier
  + Effective date
  + Quality bonus/deduction
  + Seasonal override
  + Formula or matrix
```

Rules must be immutable once used in billing.

### 5.4 Meat Production

Track:

- Live weight
- Dressed weight
- Yield percentage
- Species/grade/age
- Live-weight or carcass pricing
- Seasonal overrides
- Sale dispatch
- Invoice generation
- Herd count update
- Cost and margin calculation

### 5.5 Feed

- Custom feed formulations
- Ingredient percentages
- Dry-matter calculations
- Feed category classifications
- Milking/pregnant/growing/dry rations
- Planned versus issued feed
- Per-animal or batch consumption
- Inventory deduction
- Feed cost per liter
- Feed cost per kg gain

### 5.6 Inventory

- Tenant-defined categories
- Tenant-defined units
- Base units and conversion rules
- Stock in, stock out, adjustment, transfer
- Batch/lot tracking
- Expiry dates
- Purchase prices
- Supplier invoices
- Low-stock thresholds
- Expiry alerts
- Concurrent stock locking
- Immutable transaction ledger

Example conversion:

```text
1 bag = 50 kg
1 bale = 25 kg
1 liter = 1000 ml
```

Each stock deduction must create an inventory transaction and Kafka event.

---

## 6. API and Event Design

Use Spring Boot REST APIs with OpenAPI. Suggested API structure:

```text
/api/v1/animals
/api/v1/sheds
/api/v1/milk/sessions
/api/v1/milk/entries
/api/v1/milk/rates
/api/v1/meat/sales
/api/v1/feed/formulations
/api/v1/feed/distributions
/api/v1/inventory/categories
/api/v1/inventory/items
/api/v1/inventory/transactions
/api/v1/billing/invoices
/api/v1/reports/p-and-l
/api/v1/analytics/animal-roi
/api/v1/predictions
/api/v1/sync
```

Kafka topics:

- milk-production-events
- feed-consumption-events
- health-alert-events
- inventory-alert-events
- billing-events
- sync-events
- ai-inference-events
- audit-events

Consumers must validate tenant ID again and use tenant-aware database transactions.

---

## 7. React Frontend

### Technology

- React + TypeScript
- Tailwind CSS
- TanStack Query
- React Router
- Zustand or Redux Toolkit if complex state requires it
- PWA/IndexedDB for offline entry
- Highcharts
- React Flow
- React Hook Form
- Zod validation
- Backend or frontend PDF rendering

### Experience Requirements

- Large action buttons
- Minimal typing
- Progressive search
- Offline status indicator
- Sync queue status
- Mobile-first layouts
- Low-bandwidth mode
- Tenant branding
- Locale, units, and currency support
- Accessible keyboard and contrast support

### Key Screens

- Tenant dashboard
- Animal registry
- Animal profile and lineage
- Health calendar
- Milk entry
- Milk collection summary
- Milk rate configuration
- Meat sale/invoice
- Feed issuance
- Inventory dashboard
- Purchase entry
- Vendor/customer ledgers
- P&L reports
- AI insights
- Pricing rule builder

---

## 8. Offline Synchronization

Use a React PWA with IndexedDB.

Offline queue entities:

- Milk entries
- Feed distributions
- Weight records
- Health records
- Stock adjustments
- Sale drafts

Each queued record needs:

- Tenant ID
- User ID
- Device ID
- Client-generated UUID
- Operation type
- Device timestamp
- Server timestamp
- Sync status
- Conflict version

Server synchronization must be:

- Idempotent
- Conflict-aware
- Auditable
- Retryable
- Tenant isolated

Do not sync cached rate tables unless explicitly validated against the server.

---

## 9. AI Implementation

Begin with deterministic baselines before advanced models.

### Milk Yield Forecast

Features:

- Historical yield
- Lactation stage
- Breed
- Feed quality
- Fat/SNF
- Season
- Health events
- Weight

### Weight and Sale Prediction

Features:

- Breed
- Age
- Feeding records
- Weight history
- Cost history
- Season

### Feed Optimization

Inputs:

- Available inventory
- Feed cost
- Nutritional requirements
- Minimum constraints
- Current market cost if configured

Output:

- Recommended ration
- Estimated cost
- Projected gain
- Confidence level
- Inventory remaining

### Health Anomaly Detection

Generate an alert when:

- Yield drops unexpectedly
- Weight gain slows
- Feed conversion worsens
- Repeated heat/breeding anomalies occur

### Implementation

- Spring AI orchestration
- Python FastAPI ML service
- PostgreSQL feature views
- Kafka inference jobs
- Model version tracking
- Confidence and explanation metadata
- Manual override
- No automatic medical diagnosis or life-critical decisions

---

## 10. AWS Infrastructure

### ECS

- Separate Spring Boot API service
- Separate AI API service
- Separate Kafka consumer service
- Health checks
- Auto-scaling based on CPU, memory, and Kafka lag
- Morning/evening milk-entry scaling rules

### Database

- Multi-AZ RDS PostgreSQL
- Automated backups
- Point-in-time recovery
- Read replica for reporting
- Connection pooling
- Tenant indexes beginning with tenant_id
- Partition or archival strategy for high-volume milk/feed events

### Security

- Private subnets
- Security groups
- WAF
- TLS 1.2+
- KMS encryption
- RLS
- Secrets Manager
- Least-privilege IAM
- CloudTrail
- S3 private buckets
- Presigned upload/download URLs
- Virus scanning for documents
- MFA for super/admin roles
- Audit trail for mutations

### Remote AWS Deployment Module

Create a root Terraform module for each environment that composes the infrastructure modules. A production call should look conceptually like:

```hcl
module "cognito" {
  source = "../../modules/cognito"

  environment        = var.environment
  app_domain        = var.app_domain
  callback_urls     = var.web_callback_urls
  logout_urls       = var.web_logout_urls
  enable_mfa        = true
  ses_from_address  = var.ses_from_address
}

module "application" {
  source = "../../modules/application"

  cognito_issuer_uri = module.cognito.issuer_uri
  cognito_client_ids = module.cognito.client_ids
}
```

Terraform outputs must feed ECS task environment variables and React build configuration. AWS Cognito secrets, database credentials, Redis endpoints, Kafka bootstrap servers, and S3 buckets must use Secrets Manager or ECS task configuration with least privilege.

All AWS resources must use environment and tenant-safe naming, cost tags, and explicit deletion protection where appropriate. Terraform apply must not be able to overwrite state from another environment.

### Local Docker Compose Environment

Create `docker-compose.yml` and environment-specific override files for local development:

```text
docker-compose.yml
docker-compose.dev.yml
docker-compose.test.yml
.env.example
```

The standard local stack should include:

- PostgreSQL 16
- Redis 7
- Kafka-compatible broker such as Redpanda
- LocalStack for Cognito-compatible identity and S3 emulation
- Spring Boot API
- React PWA
- Optional FastAPI AI service
- Optional Spring Boot Kafka consumers
- Mailpit or another SMTP test sink

The Cognito emulator must provide a Cognito-like issuer, JWKS, hosted login/token endpoint, and test users. If LocalStack's local Cognito implementation does not support every hosted-UI or Lambda-trigger capability, use a self-contained OIDC test server only as a development fallback. The fallback must be controlled by the `local` Spring profile and must not be deployable with production configuration.

Example service layout:

```yaml
services:
  postgres:
    image: postgres:16

  redis:
    image: redis:7

  redpanda:
    image: redpanda-data/redpanda:v24.3.1

  localstack:
    image: localstack/localstack:4

  api:
    build: ./backend
    environment:
      SPRING_PROFILES_ACTIVE: local

  web:
    build: ./frontend

  ai:
    profiles: ["ai"]
    build: ./ai-service
```

For authentication parity, local configuration must use the same Spring Security JWT pipeline and tenant claim rules as production:

```text
JWT issuer
JWT JWKS URI
Required tenant claim
Required role claim
Allowed Cognito app-client IDs
Tenant membership repository lookup
```

Only the issuer/JWKS endpoints change between profiles:

```properties
# AWS profile
spring.security.oauth2.resourceserver.jwt.issuer-uri=https://cognito-idp.${AWS_REGION}.amazonaws.com/${POOL_ID}

# Local profile
spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localstack:4566/cognito-idp
spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localstack:4566/.well-known/jwks.json
```

Add an initialization script that creates:

- Local Cognito identity resources or local test identities
- Test app clients
- Test users for owner, supervisor, veterinarian, accountant, and worker roles
- Tenant A and Tenant B memberships
- Local S3 buckets
- Kafka topics
- Database schema and seed data

Compose startup and teardown commands:

```bash
docker compose up -d --build
docker compose logs -f api
docker compose exec postgres pg_isready
docker compose down -v
docker compose --profile ai up -d --build
```

Local Compose and AWS infrastructure must share the same environment-variable names and service contracts. Local-only emulators must be excluded from production images and Terraform deployments.

### Local-to-Production Authentication Test Matrix

| Scenario | Required result |
|---|---|
| Valid Cognito/local token | API authenticates and resolves tenant |
| Expired or malformed token | 401 Unauthorized |
| Missing tenant claim | 403 or 401 according to security policy |
| Cross-tenant claim | Request denied |
| Wrong app client/audience | Request denied |
| Disabled Cognito user | Authentication denied |
| MFA-required account | MFA challenge applied |
| Tenant membership removed | Access denied without cache eviction delay |

---

## 11. Implementation Roadmap

### Phase 1: Foundation — Weeks 1–3

Deliverables:

- Spring Boot monorepo or modular monolith
- Tenant resolution
- Amazon Cognito JWT integration
- Cognito Terraform module and remote-state bootstrap
- Docker Compose parity environment with local identity/S3/Kafka emulators
- PostgreSQL RLS
- Hibernate tenant configuration
- Redis tenant prefixes
- Kafka/MSK setup
- Base ECS infrastructure
- S3 structure
- React shell and routing
- Tenant onboarding
- Subscription management
- Audit framework
- CI/CD pipelines

Exit criteria:

- Tenant A cannot read tenant B data
- Redis/Kafka/S3 isolation verified
- Subdomain tenant resolution tested
- Flyway checksum, forward migration, and recovery procedure tested

### Phase 2: Livestock, Inventory, and Configurable Engines — Weeks 4–6

Deliverables:

- Animal registry
- Sheds and batches
- Health/breeding records
- Weight tracking
- Inventory categories, units, conversions
- Purchases and stock ledger
- Milk pricing engine
- Meat pricing engine
- Feed formulations
- Feed consumption
- Automatic inventory deduction
- Low-stock and expiry notifications

Exit criteria:

- Zero negative stock
- Rule versioning verified
- Concurrency and idempotency tests pass
- Inventory reconciliation reports balance

### Phase 3: React Dashboard, Reports, and Visualizations — Weeks 7–9

Deliverables:

- Milk entry screens
- Customer billing
- Meat invoicing
- Herd dashboard
- React Flow lineage graph
- Milk yield charts
- Feed cost/revenue charts
- Inventory gauges
- P&L dashboard
- PDF/WhatsApp delivery
- Offline PWA and sync queue
- Tenant branding

Exit criteria:

- Bulk logging usable on mobile
- Sync conflict tested
- PDF totals reconcile with ledger
- Mobile and low-network UAT passes

### Phase 4: AI and Predictive Alerts — Weeks 10–12

Deliverables:

- Milk forecasting
- Feed optimization
- Weight/sale prediction
- Health anomaly alerts
- Natural-language assistant
- Model registry and versioning
- Kafka prediction events
- Prediction confidence UI
- Explainability metadata

Exit criteria:

- Model accuracy meets approved baseline
- Predictions never affect billing automatically
- AI failures do not affect core operations
- Tenant data not shared between models

### Phase 5: Testing and Launch — Weeks 13–14

Deliverables:

- JMeter load tests
- Cross-tenant penetration tests
- UAT
- Backup restore test
- Production monitoring
- Runbooks
- Release and rollback plan
- Data migration templates
- Training materials

Exit criteria:

- No cross-tenant findings
- Peak morning/evening load passes
- RTO/RPO accepted
- Critical workflows pass UAT
- Production alerts validated

---

## 12. Testing Strategy

### Unit Tests

- Pricing rules
- Unit conversions
- Inventory ledger
- Authorization
- Tenant resolution
- Billing calculations
- Offline merge logic

### Integration Tests

- Spring Security + JWT tenant context
- PostgreSQL RLS
- Redis cache isolation
- Kafka tenant routing
- S3 path isolation
- Amazon Cognito integration and JWT integration tests
- Docker Compose startup and seed-data tests
- Terraform fmt, validate, plan, and remote-state tests
- PDF billing

### End-to-End Tests

- Register animal
- Create feed formulation
- Issue feed
- Verify inventory deduction
- Record milk
- Calculate invoice
- Record payment
- Generate P&L
- Sell animal
- Verify herd counts
- Sync offline records

### Performance Targets

- Login: under 1 second
- Dashboard: under 2 seconds
- Milk entry save: under 1 second
- Bulk 500-entry submission: under 10 seconds
- PDF generation: under 5 seconds
- 99.9% API availability target
- Morning/evening peak scaling validated

---

## 13. Acceptance Scenarios

```text
Given a logged-in supervisor with tenant A context,
When tenant A milk is recorded,
Then inventory and billing events contain tenant A only.

Given an animal is sold,
When sale is confirmed,
Then herd count decreases once and inventory remains unchanged.

Given offline milk entries exist,
When network reconnects,
Then entries sync once without duplicates.

Given a tenant changes a milk rate,
When an old invoice is reopened,
Then the original rate version remains unchanged.

Given a 50 kg bag is configured,
When 20 kg is issued,
Then total stock decreases by 40% of a bag and by 20 kg base units.
```

---

## 14. Definition of Done

A feature is complete only when:

- Tenant isolation is enforced
- API and UI validation are complete
- Audit logging exists
- Kafka events are idempotent
- Unit and integration tests pass
- Mobile layout is usable
- Error states are handled
- Security review passes
- Documentation and runbook are complete

---

## 15. Key Risks

| Risk | Mitigation |
|---|---|
| Tenant data leakage | RLS plus application tenant checks |
| Pricing disputes | Immutable rule versions and audit history |
| Inventory drift | Transaction ledger and reconciliation |
| Kafka duplication | Idempotency keys |
| Offline conflicts | UUIDs and optimistic conflict versions |
| AI unreliable recommendations | Human review and confidence thresholds |
| RDS scaling | Partitioning and read replicas |
| User adoption | Mobile-first UAT and minimal-input forms |

## Recommended Initial Release

Launch with:

- Livestock registry
- Milk production and billing
- Feed and inventory
- Basic P&L
- Offline sync
- User roles
- PDF receipts
- Configurable units/rates
- AWS deployment

Defer advanced AI and complex React Flow workflows to post-launch iterations unless required for UAT.
