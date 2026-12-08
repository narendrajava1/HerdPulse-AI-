# HerdPulse AI — User Story Dependency Graph

This graph defines the implementation order for all **165 user stories**. A story must not start until every prerequisite story or gate marked as blocking is complete.

## Reading Rules

- `FHR` is the user-story ID.
- A solid arrow means the target cannot start before the source is complete.
- Stories in the same wave may be implemented in parallel when staffing allows.
- Database or infrastructure dependencies are mandatory for application modules.
- A **Gate** is complete only after its tests and acceptance criteria pass.
- Cross-cutting tenant, authorization, audit, idempotency, and RLS requirements apply to every story.

---

## 1. Implementation Waves

```mermaid
flowchart TD
    W0[Wave 0<br/>Repository, migration, AWS state] --> W1[Wave 1<br/>Network, identity, RDS, Redis, Kafka, S3]
    W1 --> G1{Gate 1<br/>Secure tenant foundation}
    G1 --> W2[Wave 2<br/>Core database schemas]
    W2 --> G2{Gate 2<br/>Schema and RLS complete}
    G2 --> W3[Wave 3<br/>Livestock, health, inventory and pricing APIs]
    W3 --> G3{Gate 3<br/>Core domain vertical slices}
    G3 --> W4[Wave 4<br/>React screens and offline sync]
    G3 --> W5[Wave 5<br/>Billing, P&amp;L and reports]
    W4 --> G4{Gate 4<br/>Mobile and tenant UAT}
    W5 --> G4
    G4 --> W6[Wave 6<br/>AI predictions and assistant]
    G4 --> W7[Wave 7<br/>Load, security, backup and launch]
    W6 --> W7
```

---

## 2. Foundation Dependency Graph

```mermaid
flowchart TD
    F001[FHR-001<br/>Tenant database policy] --> F117[FHR-117<br/>Migration tooling]
    F117 --> F118[FHR-118<br/>Tenants table]
    F118 --> F119[FHR-119<br/>Tenant settings]
    F118 --> F120[FHR-120<br/>Subscription plans]
    F118 --> F121[FHR-121<br/>Tenant subscription]
    F118 --> F122[FHR-122<br/>Users]
    F122 --> F123[FHR-123<br/>Roles]
    F123 --> F124[FHR-124<br/>Permissions]
    F123 --> F125[FHR-125<br/>Role permissions]
    F122 --> F126[FHR-126<br/>Tenant user mapping]

    F004[FHR-004<br/>Cognito user pool] --> F005[FHR-005<br/>Cognito claims]
    F005 --> F002[FHR-002<br/>Resolve tenant JWT]
    F002 --> F003[FHR-003<br/>Reject cross tenant]
    F004 --> F006[FHR-006<br/>Privileged MFA]

    F007[FHR-007<br/>Remote state] --> F008[FHR-008<br/>Reusable Terraform]
    F008 --> F009[FHR-009<br/>Deploy ECS]
    F008 --> F010[FHR-010<br/>RDS PostgreSQL]
    F008 --> F011[FHR-011<br/>Redis]
    F008 --> F012[FHR-012<br/>Amazon MSK]
    F008 --> F013[FHR-013<br/>S3 storage]

    F003 --> GATE1{FOUNDATION GATE 1}
    F009 --> GATE1
    F010 --> GATE1
    F011 --> GATE1
    F012 --> GATE1
    F013 --> GATE1

    F010 --> F117
    F014[FHR-014<br/>Docker Compose] --> F015[FHR-015<br/>Local identities]
```

---

## 3. Core Database Dependency Graph

```mermaid
flowchart TD
    DB117[FHR-117<br/>Migration tooling] --> DB118[FHR-118<br/>Tenants]
    DB118 --> DB127[FHR-127<br/>Sheds]
    DB127 --> DB128[FHR-128<br/>Animal batches]
    DB128 --> DB129[FHR-129<br/>Animals]
    DB129 --> DB130[FHR-130<br/>Lineage]
    DB129 --> DB131[FHR-131<br/>Weights]
    DB129 --> DB132[FHR-132<br/>Health]
    DB132 --> DB133[FHR-133<br/>Vaccinations]
    DB129 --> DB134[FHR-134<br/>Breeding]
    DB134 --> DB135[FHR-135<br/>Pregnancy]

    DB127 --> DB136[FHR-136<br/>Milk sessions]
    DB136 --> DB137[FHR-137<br/>Milk entries]
    DB137 --> DB138[FHR-138<br/>Deliveries]
    DB138 --> DB139[FHR-139<br/>Milk invoices]

    DB129 --> DB140[FHR-140<br/>Meat sales]

    DB144[FHR-144<br/>Inventory categories] --> DB145[FHR-145<br/>Inventory units]
    DB145 --> DB146[FHR-146<br/>Unit conversions]
    DB146 --> DB147[FHR-147<br/>Inventory items]
    DB147 --> DB148[FHR-148<br/>Inventory batches]
    DB148 --> DB149[FHR-149<br/>Inventory transactions]

    DB147 --> DB141[FHR-141<br/>Feed formulations]
    DB141 --> DB142[FHR-142<br/>Feed ingredients]
    DB141 --> DB143[FHR-143<br/>Feed distribution]

    DB150[FHR-150<br/>Suppliers] --> DB151[FHR-151<br/>Purchase orders]
    DB151 --> DB152[FHR-152<br/>Purchase invoices]
    DB153[FHR-153<br/>Customers] --> DB154[FHR-154<br/>Payments]

    DB122[FHR-122<br/>Users] --> DB155[FHR-155<br/>Notifications]
    DB118 --> DB156[FHR-156<br/>AI predictions]
    DB122 --> DB157[FHR-157<br/>Sync events]
    DB157 --> DB158[FHR-158<br/>Sync conflicts]
    DB122 --> DB159[FHR-159<br/>Audit logs]

    DB159 --> DB160[FHR-160<br/>RLS for all tables]
    DB160 --> DB161[FHR-161<br/>Tenant indexes]
    DB161 --> DB162[FHR-162<br/>Partitioning]
    DB117 --> DB163[FHR-163<br/>Database seeds]
    DB010[FHR-010<br/>RDS] --> DB164[FHR-164<br/>Backup policy]
    DB160 --> DB165[FHR-165<br/>Schema health check]
```

---

## 4. Application Module Dependency Graph

```mermaid
flowchart TD
    DB_GATE[Database Gate<br/>FHR-117 through FHR-166] --> LIVESTOCK[Livestock / FHR-016 to FHR-030]
    DB_GATE --> HEALTH[Health / FHR-031 to FHR-041]
    DB_GATE --> MILK[Milk / FHR-042 to FHR-055]
    DB_GATE --> MEAT[Meat / FHR-056 to FHR-063]
    DB_GATE --> FEED[Feed / FHR-064 to FHR-078]
    DB_GATE --> FINANCE[Finance / FHR-079 to FHR-086]

    LIVESTOCK --> HEALTH
    LIVESTOCK --> WEIGHT[Weight / milk / meat analysis]
    WEIGHT --> MEAT

    MILK --> BILLING[Monthly milk billing]
    MEAT --> INVOICE[Meat invoicing]
    BILLING --> FINANCE
    INVOICE --> FINANCE

    FEED --> INVENTORY[Inventory deductions]
    INVENTORY --> HEALTH
    INVENTORY --> FINANCE

    MSK[FHR-012<br/>Amazon MSK] --> FEED_EVENTS[Feed events / FHR-075]
    MSK --> MILK_EVENTS[Milk events]
    MSK --> HEALTH_EVENTS[Health alerts]

    FINANCE --> REPORTS[P&amp;L / ROI / FHR-084, FHR-085]
    REPORTS --> DASHBOARD[FHR-087<br/>Tenant dashboard]

    DASHBOARD --> PWA[FHR-089<br/>PWA shell]
    PWA --> OFFLINE_MILK[FHR-090<br/>Offline milk]
    PWA --> OFFLINE_FEED[FHR-091<br/>Offline feed]
    OFFLINE_MILK --> SYNC[FHR-092<br/>Sync queued events]
    OFFLINE_FEED --> SYNC
    SYNC --> CONFLICT[FHR-093<br/>Resolve conflicts]

    GRAPH1[FHR-027<br/>Lineage graph] --> LINEAGE_UI[FHR-095<br/>React lineage]
    DASHBOARD --> SUPPLY[FHR-096<br/>Supply chain flow]
    MILK --> RULE_FLOW[FHR-097<br/>Pricing rule flow]

    PWA --> AI_DATA[FHR-099<br/>Capture AI features]
    AI_DATA --> AI_FORECAST[FHR-100<br/>Milk forecast]
    AI_FORECAST --> AI_EXPLAIN[FHR-104<br/>Explanation]
    FEED --> AI_RATION[FHR-101<br/>Feed optimizer]
    LIVESTOCK --> AI_WEIGHT[FHR-102<br/>Sale weight]
    MILK --> AI_ANOMALY[FHR-103<br/>Yield anomaly]
    AI_EXPLAIN --> AI_ASSIST[FHR-105<br/>Natural-language assistant]
```

---

## 5. Critical Story Chains

### A. Secure Tenant Foundation

```text
FHR-007 -> FHR-008 -> FHR-009 / FHR-010 / FHR-011 / FHR-012 / FHR-013
FHR-004 -> FHR-005 -> FHR-002 -> FHR-003
FHR-117 -> FHR-118 -> FHR-126 -> FHR-160 -> FHR-165 -> FHR-166
```

Gate: no tenant application API or dashboard starts until identity, RDS, RLS, and JWT gates pass.

### B. Livestock and Health

```text
FHR-127 -> FHR-128 -> FHR-129 -> FHR-130 / FHR-131 / FHR-132
FHR-132 -> FHR-133
FHR-129 -> FHR-134 -> FHR-135
FHR-135 -> FHR-039
FHR-135 -> FHR-040
```

Gate: no livestock UI starts until animal, batch, shed, and weight tables exist.

### C. Inventory and Feed

```text
FHR-144 -> FHR-145 -> FHR-146 -> FHR-147
FHR-147 -> FHR-148 -> FHR-149
FHR-147 -> FHR-141 -> FHR-142 / FHR-143
FHR-143 -> FHR-074 -> FHR-075
FHR-075 -> FHR-077 / FHR-078
```

Gate: no feed issue is allowed until ledger locking and inventory transactions are complete.

### D. Milk Billing

```text
FHR-136 -> FHR-137 -> FHR-045
FHR-046 / FHR-047 / FHR-048 -> FHR-049 / FHR-050 / FHR-051
FHR-045 -> FHR-052 -> FHR-053 -> FHR-054
FHR-053 -> FHR-086
```

Gate: no invoice can be accepted until the rate engine snapshots an immutable rate version.

### E. Meat Sales

```text
FHR-129 -> FHR-056
FHR-057 / FHR-058 / FHR-059
FHR-056 -> FHR-060 / FHR-061
FHR-060 / FHR-061 -> FHR-062 -> FHR-063
```

Gate: a confirmed meat sale must update herd state exactly once.

### F. Offline Sync

```text
FHR-089 -> FHR-090 / FHR-091
FHR-090 / FHR-091 -> FHR-092
FHR-092 -> FHR-093
FHR-093 -> FHR-112
```

Gate: all queued operations require tenant ID, user ID, device ID, UUID, and idempotency handling.

### G. AI

```text
FHR-160 -> FHR-099
FHR-099 -> FHR-100 / FHR-103
FHR-072 -> FHR-101
FHR-023 -> FHR-102
FHR-100 -> FHR-104 -> FHR-105
```

Gate: no AI feature starts until tenant isolation and core prediction data are complete.

### H. Testing and Launch

```text
FHR-106 / FHR-107 / FHR-108 / FHR-109
-> FHR-110 / FHR-111 / FHR-112 / FHR-113
-> FHR-114 -> FHR-115 -> FHR-116
```

---

## 6. Epic and ID Map

| Epic | ID Range | Purpose |
|---|---:|---|
| Tenant infrastructure | FHR-001 to FHR-015 | Authentication, AWS, Terraform, and local runtime |
| Livestock | FHR-016 to FHR-030 | Animals, sheds, batches, lineage, and weight |
| Health and breeding | FHR-031 to FHR-041 | Vaccination, disease, heat, pregnancy, and vet records |
| Milk | FHR-042 to FHR-055 | Collection, quality, pricing, billing, and analytics |
| Meat | FHR-056 to FHR-063 | Weight, sale, rates, dispatch, and invoices |
| Feed and inventory | FHR-064 to FHR-078 | Units, stock, formulations, issues, and costs |
| Finance and reporting | FHR-079 to FHR-086 | Customers, suppliers, P&amp;L, payments, and ROI |
| React and offline | FHR-087 to FHR-098 | Dashboard, PWA, synchronization, and visualization |
| AI | FHR-099 to FHR-105 | Forecasting, optimization, anomaly, and assistant |
| QA and DevOps | FHR-106 to FHR-116 | Testing, load, backup, monitoring, and release |
| Database foundation | FHR-117 to FHR-166 | Tables, RLS, indexes, migrations, seeds, backups, and data-dictionary descriptions |

---

## 7. Parallel Work Plan

The following groups may proceed simultaneously after their prerequisites pass.

| Team | Can Start After | Workstream |
|---|---|---|
| Platform team | FHR-007 | Terraform state and AWS modules |
| Identity team | FHR-004, FHR-007 | Cognito and tenant JWT |
| Backend/database team | FHR-117 | Schema migrations and RLS |
| Livestock team | FHR-127 through FHR-135 | Animal and health APIs |
| Billing team | FHR-136 through FHR-140 | Milk and meat transactions |
| Inventory team | FHR-144 through FHR-149 | Stock ledger and feed |
| Finance team | FHR-150 through FHR-154 | Suppliers, customers, and payments |
| Frontend team | FHR-087, once API contracts exist | React workflows and dashboards |
| Offline team | FHR-089 and sync API contracts | PWA queue and conflict handling |
| AI team | FHR-160 and prediction data tables | Forecasting and optimization |
| QA team | FHR-106 and usable vertical slices | Test suites and launch validation |

---

## 8. Mandatory Delivery Gates

### Foundation Gate

- [ ] FHR-001 Tenant RLS policy is enforced.
- [ ] FHR-004 and FHR-005 Cognito is configured.
- [ ] FHR-010 RDS is private and encrypted.
- [ ] FHR-014 Docker Compose reaches local parity.
- [ ] FHR-117 Flyway migration tooling, FHR-165 schema checks, and FHR-166 data-dictionary coverage pass.

### Core Domain Gate

- [ ] FHR-129 animal and FHR-127 shed schemas exist.
- [ ] FHR-137 milk entries and FHR-140 meat sales exist.
- [ ] FHR-149 inventory transaction ledger is idempotent.
- [ ] FHR-160 RLS and FHR-161 indexes are verified.

### UX Gate

- [ ] FHR-087 dashboard and FHR-088 mobile entry are usable.
- [ ] FHR-090 and FHR-091 support offline queue behavior.
- [ ] FHR-092 and FHR-093 synchronize and resolve conflicts correctly.

### Production Gate

- [ ] FHR-108 tenant isolation passes.
- [ ] FHR-110 load targets pass.
- [ ] FHR-114 restore procedure passes.
- [ ] FHR-115 alarms work.
- [ ] FHR-116 release runbook is approved.

## 9. Dependency Tracking Convention

For each story, update:

- `Status`: `Backlog`, `Ready`, `In Progress`, `Review`, or `Done`
- `Prerequisite`: all blocking IDs must be `Done`
- `Unblocked`: only when every dependency is `Done`
- `Blocked`: include the incomplete prerequisite ID

Example:

```text
FHR-075 = Ready only when FHR-012, FHR-143, FHR-149, and FHR-074 are Done.
FHR-053 = Ready only when FHR-052 and a finalized milk rate are Done.
FHR-116 = Ready only when FHR-114 and FHR-115 are Done.
```
