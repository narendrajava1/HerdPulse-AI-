# HerdPulse AI — Technology Stack

## 1. System Purpose

HerdPulse AI is a multi-tenant SaaS platform for livestock, milk, meat, feed, inventory, finance, reporting, offline operations, and predictive analytics.

Every runtime component must support tenant isolation, auditability, observability, and infrastructure parity between local and AWS environments.

---

## 2. Big-Picture Architecture

```mermaid
flowchart TD
    U[Farm workers and owners] -->|HTTPS, PWA| CF[Amazon CloudFront]
    ADM[Super admin and web admin] --> CF

    CF --> FE[React 18+ PWA\nTypeScript + Tailwind CSS]
    FE -->|OIDC Authorization Code + PKCE| COG[Amazon Cognito User Pool]
    COG -->|OIDC/JWT access and ID tokens| FE

    FE -->|REST + JWT| ALB[Application Load Balancer]
    ALB --> ECS[Spring Boot REST API on ECS Fargate]

    ECS --> SEC[Spring Security JWT validation]
    SEC --> TEN[Tenant resolver and authorization]
    TEN --> DB[(Amazon RDS PostgreSQL 16\nRLS + tenant_id)]
    TEN --> CACHE[(Amazon ElastiCache Redis 7\nTenant-prefixed keys)]

    ECS -->|TenantId, eventId, idempotency key| MSK[Amazon MSK Apache Kafka]
    MSK --> CON[Spring Boot Kafka consumers]
    MSK --> AIJ[AI event jobs]

    CON --> DB
    CON --> CACHE
    CON --> INV[Inventory ledger and alerts]

    ECS --> S3[Amazon S3\ntenant_id partitioned objects]
    ECS --> PDF[Invoice and report generation]

    AIJ --> AIS[Python FastAPI AI service]
    AIS --> DB
    AIS --> ML[Forecast and optimization models]
    AIS --> MSK

    ECS --> SECRES[Secrets Manager]
    ECS --> OBS[CloudWatch + alarms]
    ECS --> AUD[Audit event stream]

    subgraph Local Development
        LC[Docker Compose]
        LC --> LP[(PostgreSQL)]
        LC --> LR[(Redis)]
        LC --> LK[Redpanda or Kafka-compatible broker]
        LC --> LID[Local Cognito/OIDC test identity]
        LC --> LS[LocalStack S3/Cognito emulation]
        LC --> LAPI[Spring Boot API]
        LC --> LWEB[React PWA]
        LC --> LAI[Optional FastAPI AI]
    end

    subgraph Delivery and Infrastructure
        GH[GitHub Actions]
        TF[Terraform modules]
        GH --> TF
        TF --> ECS
        TF --> COG
        TF --> DB
        TF --> CACHE
        TF --> MSK
        TF --> S3
        TF --> CF
    end

    style U fill:#dff4ff,stroke:#2f81f7
    style FE fill:#e9dcff,stroke:#7c3aed
    style ECS fill:#dff8df,stroke:#238636
    style DB fill:#fff1d6,stroke:#d97706
    style MSK fill:#ffe6d5,stroke:#ea580c
    style COG fill:#ffd9d9,stroke:#dc2626
```

---

## 3. Frontend Technology

| Area | Technology | Purpose |
|---|---|---|
| Web application | React 18+ | Responsive tenant application |
| Language | TypeScript | Type-safe component and API contracts |
| Styling | Tailwind CSS | Fast, responsive, mobile-first UI |
| Routing | React Router | Protected application routes |
| Server state | TanStack Query | Caching, mutations, retries, invalidation |
| Client state | Zustand or Redux Toolkit | Local UI state when required |
| Forms | React Hook Form | Fast, validated data entry |
| Schema validation | Zod | Shared frontend validation rules |
| Charts | Highcharts + highcharts-react-official | Yield, feed, revenue, P&L, stock gauges |
| Graph visualization | React Flow | Lineage, supply-chain, and pricing rule graphs |
| Authentication | Amazon Cognito hosted UI or Cognito SDK | PKCE login and token refresh |
| Offline storage | IndexedDB | Local farm worker records and sync queue |
| Offline PWA | Service Worker / web manifest | Installable application and cached shell |
| PDF sharing | Browser print or backend PDF API | Receipts and customer invoices |
| Customer sharing | WhatsApp share/deep-link action | Send generated invoice or receipt |
| Testing | Vitest, React Testing Library, Playwright | Unit, component, and end-to-end tests |

### Frontend Requirements

- Mobile-first layouts with large action areas
- Minimal typing for bulk milk and feed entry
- Offline status and synchronization indicators
- Tenant branding loaded only for authorized tenants
- Locale, timezone, currency, unit, and language support
- Accessible keyboard navigation and contrast
- No cross-tenant data in browser cache

---

## 4. Backend Technology

| Area | Technology | Purpose |
|---|---|---|
| Runtime | Java 21 | Long-term support application runtime |
| Framework | Spring Boot 3 | REST APIs, configuration, and operational endpoints |
| Security | Spring Security | JWT resource-server authentication |
| Identity | Amazon Cognito OIDC/JWT | Authentication and managed user lifecycle |
| Persistence | Spring Data JPA/Hibernate 6 | Tenant-aware relational entities |
| Multi-tenancy | Hibernate `@TenantId` + PostgreSQL RLS | Defensive tenant isolation |
| API specification | OpenAPI/Swagger | Contract-first REST documentation |
| Validation | Jakarta Validation | DTO and request validation |
| Mapping | MapStruct or explicit mappers | Entity/DTO boundary mapping |
| Database migrations | Flyway | PostgreSQL SQL-first, versioned, auditable schema changes |
| Caching | Spring Data Redis / RedisTemplate | Tenant-prefixed cache entries |
| Messaging | Spring Kafka | Kafka producers and consumers |
| AI orchestration | Spring AI | Prediction service integration and prompts |
| PDF | Approved server-side PDF library | Immutable invoice and report output |
| Testing | JUnit 5, Mockito, Spring Boot Test | Unit and integration coverage |
| Container testing | Testcontainers | Real PostgreSQL, Redis, and Kafka tests |

### Backend API Style

- REST/JSON APIs under versioned `/api/v1` paths
- OpenAPI documentation on non-production or explicitly protected environments
- JWT authentication and tenant authorization on every endpoint
- Optimistic locking or conflict versions for mutable records
- Idempotency keys for retries and event consumption
- Structured error responses and audit events

---

## 5. Identity and Authentication

| Capability | Technology |
|---|---|
| Production identity provider | Amazon Cognito User Pool |
| Browser/mobile protocol | OAuth 2.0 Authorization Code + PKCE |
| API token format | JWT access/ID tokens |
| Web app client | Separate Cognito app client |
| PWA/mobile app client | Separate Cognito app client |
| MFA | Cognito MFA for privileged roles |
| User verification | Cognito plus SES email delivery |
| Custom tenant attributes | Cognito custom tenant and role attributes |
| Password lifecycle | Managed by Cognito |
| Backend authorization | Tenant membership lookup plus Spring Security |
| Local identity | LocalStack Cognito or an OIDC-compatible test server |

Cognito groups may represent reusable role templates, but tenant authorization must be derived from application user-to-tenant membership and not accepted solely from request headers.

---

## 6. Database and Data Technology

| Area | Technology | Purpose |
|---|---|---|
| Production database | Amazon RDS for PostgreSQL 16, Multi-AZ | Transactional data |
| Local database | PostgreSQL 16 container | Local parity |
| Isolation | `tenant_id` + PostgreSQL RLS | Strict data isolation |
| ORM | Hibernate 6 / Spring Data JPA | Entity persistence |
| Configuration storage | PostgreSQL JSONB | Tenant settings and flexible rule payloads |
| Migration | Flyway | PostgreSQL schema version control |
| Pooling | HikariCP | Database connection management |
| Reporting replica | Optional RDS read replica | Heavy report/query isolation |
| Cache | Redis 7 / Amazon ElastiCache | Tenant dashboards and rate lookups |

Database keys and tenant-aware indexes must begin with or include `tenant_id` where practical.

---

## 7. Messaging and Event Streaming

| Area | Technology | Purpose |
|---|---|---|
| Production streaming | Amazon MSK / Apache Kafka | Durable domain events |
| Local streaming | Redpanda or Kafka-compatible container | Fast local parity |
| Producer | Spring Kafka | Publish tenant-scoped events |
| Consumer | Spring Kafka | Inventory, billing, alert, and AI processing |
| Serialization | JSON plus schema/version metadata | API and event compatibility |
| Required event fields | `tenantId`, `eventId`, `eventType`, `occurredAt` | Isolation and traceability |
| Deduplication | Idempotency keys and processed-event records | Prevent duplicate effects |

Core event topics:

- `milk-production-events`
- `feed-consumption-events`
- `health-alert-events`
- `inventory-alert-events`
- `billing-events`
- `sync-events`
- `ai-inference-events`
- `audit-events`

---

## 8. AI and Predictive Analytics

| Area | Technology | Purpose |
|---|---|---|
| AI orchestration | Spring AI | Request orchestration and prompt integration |
| ML API | Python 3 FastAPI | Independent prediction services |
| Data processing | pandas and NumPy | Feature creation and analysis |
| Baseline ML | scikit-learn | Regression, classification, and anomaly baselines |
| Deep learning | PyTorch or TensorFlow, only if required | Advanced model experiments |
| Feature source | PostgreSQL tenant-filtered feature views | Historical model inputs |
| Event trigger | Kafka/AI inference topics | Batch or asynchronous predictions |
| Model metadata | Model ID, version, confidence, feature reference | Explainable result output |
| Natural-language assistant | Retrieval constrained to tenant data | Farm questions and summaries |

AI outputs are advisory. Medical diagnosis, inventory mutation, and billing totals must not be executed automatically without approved human or deterministic validation.

---

## 9. AWS Infrastructure

| AWS Capability | Service |
|---|---|
| DNS and wildcard tenant routing | Route 53 |
| TLS certificates | AWS Certificate Manager |
| CDN and static assets | CloudFront |
| Load balancing | Application Load Balancer |
| Backend container runtime | ECS Fargate |
| Container registry | Amazon ECR |
| Database | RDS for PostgreSQL Multi-AZ |
| Cache | ElastiCache for Redis |
| Streaming | Amazon MSK |
| Object storage | Amazon S3 |
| Identity | Amazon Cognito |
| Email | Amazon SES |
| Secrets | AWS Secrets Manager |
| Encryption | AWS KMS |
| Logs, metrics, and alarms | Amazon CloudWatch |
| Security controls | AWS WAF, security groups, private subnets |
| Audit and API activity | AWS CloudTrail |
| File/network protection | VPC, private endpoints, least-privilege IAM |
| Optional search/logging | OpenSearch or CloudWatch Logs Insights |

---

## 10. Infrastructure as Code

| Area | Technology |
|---|---|
| Infrastructure language | Terraform |
| State backend | S3 + DynamoDB locking |
| State encryption | KMS |
| Module boundaries | Cognito, networking, RDS, Redis, MSK, ECS, S3, DNS, monitoring |
| Environments | `dev`, `staging`, `prod` |
| CI/CD | GitHub Actions |
| AWS authentication in CI | GitHub Actions OIDC and IAM role assumption |
| Terraform validation | `fmt`, `validate`, `plan`, policy checks |
| Deployment approval | Required reviewer for production apply |

### Terraform Repository Layout

```text
infra/
  bootstrap/
    remote-state/
  modules/
    cognito/
    networking/
    rds/
    redis/
    msk/
    ecs/
    s3/
    route53/
    secrets/
    monitoring/
  environments/
    dev/
    staging/
    prod/
```

All module inputs and outputs must be explicit. Environment state must be isolated and never committed to source control.

---

## 11. Local Development

| Component | Local Technology |
|---|---|
| Full stack orchestration | Docker Compose |
| Application containers | Docker |
| Database | PostgreSQL 16 container |
| Cache | Redis 7 container |
| Kafka-compatible broker | Redpanda container |
| Identity and S3 emulation | LocalStack or separate OIDC test service |
| Email testing | Mailpit or SMTP test sink |
| API service | Spring Boot container |
| Web service | React/Vite or React dev container |
| AI service | Optional FastAPI container |
| Seed/test data | Compose initialization scripts and migrations |

Recommended services:

```text
docker-compose.yml
docker-compose.dev.yml
docker-compose.test.yml
.env.example
```

Local Compose and AWS deployments must use the same application environment names and service contracts. Only the issuer, service endpoints, and infrastructure implementations change by profile.

---

## 12. Observability and Operations

| Area | Technology |
|---|---|
| Application metrics | Micrometer + CloudWatch |
| Structured logs | JSON application logging |
| Distributed tracing | AWS X-Ray or OpenTelemetry |
| Dashboards | CloudWatch or Grafana-compatible metrics |
| Alerts | CloudWatch alarms and notification channel |
| Health checks | Spring Boot Actuator |
| Container logs | ECS logs to CloudWatch Logs |
| Audit trail | Immutable application audit records |
| Backups | RDS snapshots, PITR, S3 lifecycle/versioning |

Key operational metrics:

- Morning/evening milk-entry latency
- API error and timeout rates
- Tenant resolution failures
- Kafka lag and retry count
- Inventory deduction failures
- RDS connections and latency
- Cache hit and miss rates
- Cognito authentication failures
- ECS CPU, memory, and restart count
- AI job duration and confidence drift

---

## 13. Security Technology and Controls

- TLS for all external communication
- Cognito OIDC/JWT authentication
- Spring Security authorization
- Hibernate tenant context and PostgreSQL RLS
- Tenant-prefixed Redis keys
- Tenant IDs in Kafka headers/payloads
- Tenant-prefixed S3 object keys
- Secrets Manager for credentials
- KMS encryption for data and state
- WAF and private service subnets
- Presigned URLs for restricted uploads/downloads
- MFA for privileged identities
- Role-based and tenant membership authorization
- Immutable audit records
- Input and file validation
- Virus scanning before document processing
- GitHub Actions OIDC instead of static AWS credentials

---

## 14. Testing and Quality

| Test Type | Technology/Approach |
|---|---|
| Backend unit | JUnit 5 and Mockito |
| Backend integration | Spring Boot Test |
| Real infrastructure integration | Testcontainers |
| Frontend unit/component | Vitest and React Testing Library |
| Browser end-to-end | Playwright |
| Load and scale | Apache JMeter |
| API contract | OpenAPI and integration tests |
| Security | Tenant isolation and JWT negative tests |
| Infrastructure | Terraform validate and policy checks |
| Offline | IndexedDB queue and Playwright/Cypress-style sync tests |

Performance goals:

- Login under 1 second
- Dashboard under 2 seconds
- Milk entry save under 1 second
- 500 bulk entries under 10 seconds
- PDF under 5 seconds
- 99.9% API availability target

---

## 15. CI/CD

A GitHub Actions pipeline should provide:

1. Backend compile and unit tests
2. Frontend lint, type-check, and tests
3. Docker image build and vulnerability scan
4. Terraform format and validation
5. Terraform plan with PR artifacts
6. Integration tests using containers
7. OIDC-based AWS deployment
8. ECS rolling deployment
9. Health and smoke test validation
10. Automatic rollback or blocked release on failure

Production releases should require an approved Terraform plan and application deployment.

---

## 16. Technology Decision Summary

| Decision | Selected Technology |
|---|---|
| Frontend | React + TypeScript + Tailwind + PWA |
| Backend | Java 21 + Spring Boot 3 |
| Identity | Amazon Cognito |
| Database | PostgreSQL on RDS |
| Cache | Redis / ElastiCache |
| Streaming | Apache Kafka / Amazon MSK |
| AI | Spring AI + Python FastAPI |
| Charts | Highcharts |
| Graphs | React Flow |
| Cloud runtime | AWS ECS Fargate |
| Infrastructure | Terraform modules |
| Local stack | Docker Compose + PostgreSQL + Redis + Redpanda + LocalStack |
| Storage | Amazon S3 |
| CI/CD | GitHub Actions |
| Load testing | JMeter |
| End-to-end testing | Playwright |

This stack is intended to provide mobile/offline usability, strict multi-tenancy, cloud scalability, and infrastructure parity across development and production.
