# HerdPulse AI — User Stories

This folder contains **166** small, implementation-ready user stories generated from `FEAHERD000IMPLEMENTATION_PLAN.md`.

## How to Use

- Start with the dependency graph in [`USER_STORIES_GRAPH.md`](../USER_STORIES_GRAPH.md).

- One story should normally fit in one focused implementation or PR.
- Update Status from `Backlog` to `In Progress`, `Review`, or `Done`.
- Follow dependencies listed in each story.
- Keep acceptance criteria testable.
- All stories inherit the cross-cutting tenant isolation and audit requirements.

## Epics

- [Tenant Infra](./tenant_infra/) — 15 stories
- [Livestock](./livestock/) — 15 stories
- [Health Breeding](./health_breeding/) — 11 stories
- [Milk](./milk/) — 14 stories
- [Meat](./meat/) — 8 stories
- [Feed Inventory](./feed_inventory/) — 15 stories
- [Finance Reporting](./finance_reporting/) — 8 stories
- [Frontend Offline](./frontend_offline/) — 12 stories
- [Ai](./ai/) — 7 stories
- [Qa Devops](./qa_devops/) — 11 stories
- [Database Foundation](./database_foundation/) — 50 stories

## Story Index

| ID | Epic | User Story | Priority | File |
|---|---|---|---|---|
| FHR-001 | Tenant Infra | Create tenant database policy | Must have | [`FHR-001-create-tenant-database-policy.md`](./tenant_infra/FHR-001-create-tenant-database-policy.md) |
| FHR-002 | Tenant Infra | Resolve tenant from Cognito JWT | Must have | [`FHR-002-resolve-tenant-from-cognito-jwt.md`](./tenant_infra/FHR-002-resolve-tenant-from-cognito-jwt.md) |
| FHR-003 | Tenant Infra | Reject cross-tenant JWT access | Must have | [`FHR-003-reject-cross-tenant-jwt-access.md`](./tenant_infra/FHR-003-reject-cross-tenant-jwt-access.md) |
| FHR-004 | Tenant Infra | Configure Cognito user pool | Must have | [`FHR-004-configure-cognito-user-pool.md`](./tenant_infra/FHR-004-configure-cognito-user-pool.md) |
| FHR-005 | Tenant Infra | Configure Cognito custom claims | Must have | [`FHR-005-configure-cognito-custom-claims.md`](./tenant_infra/FHR-005-configure-cognito-custom-claims.md) |
| FHR-006 | Tenant Infra | Provision MFA for privileged roles | Must have | [`FHR-006-provision-mfa-for-privileged-roles.md`](./tenant_infra/FHR-006-provision-mfa-for-privileged-roles.md) |
| FHR-007 | Tenant Infra | Create remote Terraform state | Must have | [`FHR-007-create-remote-terraform-state.md`](./tenant_infra/FHR-007-create-remote-terraform-state.md) |
| FHR-008 | Tenant Infra | Create reusable Terraform modules | Must have | [`FHR-008-create-reusable-terraform-modules.md`](./tenant_infra/FHR-008-create-reusable-terraform-modules.md) |
| FHR-009 | Tenant Infra | Deploy Spring Boot with ECS | Must have | [`FHR-009-deploy-spring-boot-with-ecs.md`](./tenant_infra/FHR-009-deploy-spring-boot-with-ecs.md) |
| FHR-010 | Tenant Infra | Provision RDS PostgreSQL | Must have | [`FHR-010-provision-rds-postgresql.md`](./tenant_infra/FHR-010-provision-rds-postgresql.md) |
| FHR-011 | Tenant Infra | Provision Redis | Must have | [`FHR-011-provision-redis.md`](./tenant_infra/FHR-011-provision-redis.md) |
| FHR-012 | Tenant Infra | Provision Amazon MSK | Must have | [`FHR-012-provision-amazon-msk.md`](./tenant_infra/FHR-012-provision-amazon-msk.md) |
| FHR-013 | Tenant Infra | Provision S3 document storage | Must have | [`FHR-013-provision-s3-document-storage.md`](./tenant_infra/FHR-013-provision-s3-document-storage.md) |
| FHR-014 | Tenant Infra | Create local Docker Compose stack | Must have | [`FHR-014-create-local-docker-compose-stack.md`](./tenant_infra/FHR-014-create-local-docker-compose-stack.md) |
| FHR-015 | Tenant Infra | Seed local Cognito identities | Must have | [`FHR-015-seed-local-cognito-identities.md`](./tenant_infra/FHR-015-seed-local-cognito-identities.md) |
| FHR-016 | Livestock | Create animal record | Must have | [`FHR-016-create-animal-record.md`](./livestock/FHR-016-create-animal-record.md) |
| FHR-017 | Livestock | Prevent duplicate tags | Must have | [`FHR-017-prevent-duplicate-tags.md`](./livestock/FHR-017-prevent-duplicate-tags.md) |
| FHR-018 | Livestock | Create batch record | Must have | [`FHR-018-create-batch-record.md`](./livestock/FHR-018-create-batch-record.md) |
| FHR-019 | Livestock | Create shed record | Must have | [`FHR-019-create-shed-record.md`](./livestock/FHR-019-create-shed-record.md) |
| FHR-020 | Livestock | Assign animal to shed | Must have | [`FHR-020-assign-animal-to-shed.md`](./livestock/FHR-020-assign-animal-to-shed.md) |
| FHR-021 | Livestock | Record acquisition details | Must have | [`FHR-021-record-acquisition-details.md`](./livestock/FHR-021-record-acquisition-details.md) |
| FHR-022 | Livestock | View animal profile | Must have | [`FHR-022-view-animal-profile.md`](./livestock/FHR-022-view-animal-profile.md) |
| FHR-023 | Livestock | Record weight | Must have | [`FHR-023-record-weight.md`](./livestock/FHR-023-record-weight.md) |
| FHR-024 | Livestock | Calculate average daily gain | Must have | [`FHR-024-calculate-average-daily-gain.md`](./livestock/FHR-024-calculate-average-daily-gain.md) |
| FHR-025 | Livestock | Record sire lineage | Must have | [`FHR-025-record-sire-lineage.md`](./livestock/FHR-025-record-sire-lineage.md) |
| FHR-026 | Livestock | Record dam lineage | Must have | [`FHR-026-record-dam-lineage.md`](./livestock/FHR-026-record-dam-lineage.md) |
| FHR-027 | Livestock | Render lineage graph | Must have | [`FHR-027-render-lineage-graph.md`](./livestock/FHR-027-render-lineage-graph.md) |
| FHR-028 | Livestock | Mark animal sold | Must have | [`FHR-028-mark-animal-sold.md`](./livestock/FHR-028-mark-animal-sold.md) |
| FHR-029 | Livestock | Mark animal transferred | Must have | [`FHR-029-mark-animal-transferred.md`](./livestock/FHR-029-mark-animal-transferred.md) |
| FHR-030 | Livestock | Mark animal deceased | Must have | [`FHR-030-mark-animal-deceased.md`](./livestock/FHR-030-mark-animal-deceased.md) |
| FHR-031 | Health Breeding | Record vaccination | Must have | [`FHR-031-record-vaccination.md`](./health_breeding/FHR-031-record-vaccination.md) |
| FHR-032 | Health Breeding | Create vaccination schedule | Must have | [`FHR-032-create-vaccination-schedule.md`](./health_breeding/FHR-032-create-vaccination-schedule.md) |
| FHR-033 | Health Breeding | Record deworming | Must have | [`FHR-033-record-deworming.md`](./health_breeding/FHR-033-record-deworming.md) |
| FHR-034 | Health Breeding | Record disease event | Must have | [`FHR-034-record-disease-event.md`](./health_breeding/FHR-034-record-disease-event.md) |
| FHR-035 | Health Breeding | Record heat observation | Must have | [`FHR-035-record-heat-observation.md`](./health_breeding/FHR-035-record-heat-observation.md) |
| FHR-036 | Health Breeding | Schedule heat reminder | Must have | [`FHR-036-schedule-heat-reminder.md`](./health_breeding/FHR-036-schedule-heat-reminder.md) |
| FHR-037 | Health Breeding | Record mating or AI | Must have | [`FHR-037-record-mating-or-ai.md`](./health_breeding/FHR-037-record-mating-or-ai.md) |
| FHR-038 | Health Breeding | Record pregnancy | Must have | [`FHR-038-record-pregnancy.md`](./health_breeding/FHR-038-record-pregnancy.md) |
| FHR-039 | Health Breeding | Calculate calving or kidding due date | Must have | [`FHR-039-calculate-calving-or-kidding-due-date.md`](./health_breeding/FHR-039-calculate-calving-or-kidding-due-date.md) |
| FHR-040 | Health Breeding | Send due-date alert | Must have | [`FHR-040-send-due-date-alert.md`](./health_breeding/FHR-040-send-due-date-alert.md) |
| FHR-041 | Health Breeding | Record vet visit | Must have | [`FHR-041-record-vet-visit.md`](./health_breeding/FHR-041-record-vet-visit.md) |
| FHR-042 | Milk | Create milk collection session | Must have | [`FHR-042-create-milk-collection-session.md`](./milk/FHR-042-create-milk-collection-session.md) |
| FHR-043 | Milk | Record animal milk yield | Must have | [`FHR-043-record-animal-milk-yield.md`](./milk/FHR-043-record-animal-milk-yield.md) |
| FHR-044 | Milk | Record shed milk yield | Must have | [`FHR-044-record-shed-milk-yield.md`](./milk/FHR-044-record-shed-milk-yield.md) |
| FHR-045 | Milk | Validate milk entry quality | Must have | [`FHR-045-validate-milk-entry-quality.md`](./milk/FHR-045-validate-milk-entry-quality.md) |
| FHR-046 | Milk | Configure cow milk base rate | Must have | [`FHR-046-configure-cow-milk-base-rate.md`](./milk/FHR-046-configure-cow-milk-base-rate.md) |
| FHR-047 | Milk | Configure buffalo milk base rate | Must have | [`FHR-047-configure-buffalo-milk-base-rate.md`](./milk/FHR-047-configure-buffalo-milk-base-rate.md) |
| FHR-048 | Milk | Configure goat milk base rate | Must have | [`FHR-048-configure-goat-milk-base-rate.md`](./milk/FHR-048-configure-goat-milk-base-rate.md) |
| FHR-049 | Milk | Configure fat-SNF matrix | Must have | [`FHR-049-configure-fat-snf-matrix.md`](./milk/FHR-049-configure-fat-snf-matrix.md) |
| FHR-050 | Milk | Configure milk formula | Must have | [`FHR-050-configure-milk-formula.md`](./milk/FHR-050-configure-milk-formula.md) |
| FHR-051 | Milk | Configure customer milk tier | Must have | [`FHR-051-configure-customer-milk-tier.md`](./milk/FHR-051-configure-customer-milk-tier.md) |
| FHR-052 | Milk | Calculate milk invoice line | Must have | [`FHR-052-calculate-milk-invoice-line.md`](./milk/FHR-052-calculate-milk-invoice-line.md) |
| FHR-053 | Milk | Create monthly milk bill | Must have | [`FHR-053-create-monthly-milk-bill.md`](./milk/FHR-053-create-monthly-milk-bill.md) |
| FHR-054 | Milk | Record milk payment | Must have | [`FHR-054-record-milk-payment.md`](./milk/FHR-054-record-milk-payment.md) |
| FHR-055 | Milk | View milk yield chart | Must have | [`FHR-055-view-milk-yield-chart.md`](./milk/FHR-055-view-milk-yield-chart.md) |
| FHR-056 | Meat | Record meat animal weight | Must have | [`FHR-056-record-meat-animal-weight.md`](./meat/FHR-056-record-meat-animal-weight.md) |
| FHR-057 | Meat | Configure live-weight meat rate | Must have | [`FHR-057-configure-live-weight-meat-rate.md`](./meat/FHR-057-configure-live-weight-meat-rate.md) |
| FHR-058 | Meat | Configure dressed-weight meat rate | Must have | [`FHR-058-configure-dressed-weight-meat-rate.md`](./meat/FHR-058-configure-dressed-weight-meat-rate.md) |
| FHR-059 | Meat | Configure seasonal meat override | Must have | [`FHR-059-configure-seasonal-meat-override.md`](./meat/FHR-059-configure-seasonal-meat-override.md) |
| FHR-060 | Meat | Create live animal sale | Must have | [`FHR-060-create-live-animal-sale.md`](./meat/FHR-060-create-live-animal-sale.md) |
| FHR-061 | Meat | Create dressed meat sale | Must have | [`FHR-061-create-dressed-meat-sale.md`](./meat/FHR-061-create-dressed-meat-sale.md) |
| FHR-062 | Meat | Update herd after meat sale | Must have | [`FHR-062-update-herd-after-meat-sale.md`](./meat/FHR-062-update-herd-after-meat-sale.md) |
| FHR-063 | Meat | Generate meat invoice | Must have | [`FHR-063-generate-meat-invoice.md`](./meat/FHR-063-generate-meat-invoice.md) |
| FHR-064 | Feed Inventory | Create inventory category | Must have | [`FHR-064-create-inventory-category.md`](./feed_inventory/FHR-064-create-inventory-category.md) |
| FHR-065 | Feed Inventory | Create inventory unit | Must have | [`FHR-065-create-inventory-unit.md`](./feed_inventory/FHR-065-create-inventory-unit.md) |
| FHR-066 | Feed Inventory | Configure unit conversion | Must have | [`FHR-066-configure-unit-conversion.md`](./feed_inventory/FHR-066-configure-unit-conversion.md) |
| FHR-067 | Feed Inventory | Create inventory item | Must have | [`FHR-067-create-inventory-item.md`](./feed_inventory/FHR-067-create-inventory-item.md) |
| FHR-068 | Feed Inventory | Receive inventory purchase | Must have | [`FHR-068-receive-inventory-purchase.md`](./feed_inventory/FHR-068-receive-inventory-purchase.md) |
| FHR-069 | Feed Inventory | Lock inventory batch deduction | Must have | [`FHR-069-lock-inventory-batch-deduction.md`](./feed_inventory/FHR-069-lock-inventory-batch-deduction.md) |
| FHR-070 | Feed Inventory | Configure reorder threshold | Must have | [`FHR-070-configure-reorder-threshold.md`](./feed_inventory/FHR-070-configure-reorder-threshold.md) |
| FHR-071 | Feed Inventory | Configure expiry threshold | Must have | [`FHR-071-configure-expiry-threshold.md`](./feed_inventory/FHR-071-configure-expiry-threshold.md) |
| FHR-072 | Feed Inventory | Create feed formulation | Must have | [`FHR-072-create-feed-formulation.md`](./feed_inventory/FHR-072-create-feed-formulation.md) |
| FHR-073 | Feed Inventory | Assign feed formulation to category | Must have | [`FHR-073-assign-feed-formulation-to-category.md`](./feed_inventory/FHR-073-assign-feed-formulation-to-category.md) |
| FHR-074 | Feed Inventory | Issue daily feed | Must have | [`FHR-074-issue-daily-feed.md`](./feed_inventory/FHR-074-issue-daily-feed.md) |
| FHR-075 | Feed Inventory | Deduct inventory from feed event | Must have | [`FHR-075-deduct-inventory-from-feed-event.md`](./feed_inventory/FHR-075-deduct-inventory-from-feed-event.md) |
| FHR-076 | Feed Inventory | Record medicine usage | Must have | [`FHR-076-record-medicine-usage.md`](./feed_inventory/FHR-076-record-medicine-usage.md) |
| FHR-077 | Feed Inventory | Calculate feed cost per liter | Must have | [`FHR-077-calculate-feed-cost-per-liter.md`](./feed_inventory/FHR-077-calculate-feed-cost-per-liter.md) |
| FHR-078 | Feed Inventory | Calculate feed cost per gain | Must have | [`FHR-078-calculate-feed-cost-per-gain.md`](./feed_inventory/FHR-078-calculate-feed-cost-per-gain.md) |
| FHR-079 | Finance Reporting | Create customer record | Should have | [`FHR-079-create-customer-record.md`](./finance_reporting/FHR-079-create-customer-record.md) |
| FHR-080 | Finance Reporting | Create supplier record | Should have | [`FHR-080-create-supplier-record.md`](./finance_reporting/FHR-080-create-supplier-record.md) |
| FHR-081 | Finance Reporting | Record supplier purchase invoice | Should have | [`FHR-081-record-supplier-purchase-invoice.md`](./finance_reporting/FHR-081-record-supplier-purchase-invoice.md) |
| FHR-082 | Finance Reporting | Record operational expense | Should have | [`FHR-082-record-operational-expense.md`](./finance_reporting/FHR-082-record-operational-expense.md) |
| FHR-083 | Finance Reporting | Record customer payment | Should have | [`FHR-083-record-customer-payment.md`](./finance_reporting/FHR-083-record-customer-payment.md) |
| FHR-084 | Finance Reporting | Generate P&L summary | Should have | [`FHR-084-generate-p-and-l-summary.md`](./finance_reporting/FHR-084-generate-p-and-l-summary.md) |
| FHR-085 | Finance Reporting | Calculate animal ROI | Should have | [`FHR-085-calculate-animal-roi.md`](./finance_reporting/FHR-085-calculate-animal-roi.md) |
| FHR-086 | Finance Reporting | Create WhatsApp invoice action | Should have | [`FHR-086-create-whatsapp-invoice-action.md`](./finance_reporting/FHR-086-create-whatsapp-invoice-action.md) |
| FHR-087 | Frontend Offline | Create tenant dashboard | Must have | [`FHR-087-create-tenant-dashboard.md`](./frontend_offline/FHR-087-create-tenant-dashboard.md) |
| FHR-088 | Frontend Offline | Build mobile milk entry | Must have | [`FHR-088-build-mobile-milk-entry.md`](./frontend_offline/FHR-088-build-mobile-milk-entry.md) |
| FHR-089 | Frontend Offline | Enable PWA install | Must have | [`FHR-089-enable-pwa-install.md`](./frontend_offline/FHR-089-enable-pwa-install.md) |
| FHR-090 | Frontend Offline | Queue milk entry offline | Must have | [`FHR-090-queue-milk-entry-offline.md`](./frontend_offline/FHR-090-queue-milk-entry-offline.md) |
| FHR-091 | Frontend Offline | Queue feed issue offline | Must have | [`FHR-091-queue-feed-issue-offline.md`](./frontend_offline/FHR-091-queue-feed-issue-offline.md) |
| FHR-092 | Frontend Offline | Sync queued events | Must have | [`FHR-092-sync-queued-events.md`](./frontend_offline/FHR-092-sync-queued-events.md) |
| FHR-093 | Frontend Offline | Resolve offline sync conflict | Must have | [`FHR-093-resolve-offline-sync-conflict.md`](./frontend_offline/FHR-093-resolve-offline-sync-conflict.md) |
| FHR-094 | Frontend Offline | Display tenant branding | Must have | [`FHR-094-display-tenant-branding.md`](./frontend_offline/FHR-094-display-tenant-branding.md) |
| FHR-095 | Frontend Offline | Render animal lineage graph | Must have | [`FHR-095-render-animal-lineage-graph.md`](./frontend_offline/FHR-095-render-animal-lineage-graph.md) |
| FHR-096 | Frontend Offline | Render supply-chain flow | Must have | [`FHR-096-render-supply-chain-flow.md`](./frontend_offline/FHR-096-render-supply-chain-flow.md) |
| FHR-097 | Frontend Offline | Build pricing rule flow | Must have | [`FHR-097-build-pricing-rule-flow.md`](./frontend_offline/FHR-097-build-pricing-rule-flow.md) |
| FHR-098 | Frontend Offline | Render inventory gauges | Must have | [`FHR-098-render-inventory-gauges.md`](./frontend_offline/FHR-098-render-inventory-gauges.md) |
| FHR-099 | Ai | Capture forecast feature data | Could have | [`FHR-099-capture-forecast-feature-data.md`](./ai/FHR-099-capture-forecast-feature-data.md) |
| FHR-100 | Ai | Forecast milk yield | Could have | [`FHR-100-forecast-milk-yield.md`](./ai/FHR-100-forecast-milk-yield.md) |
| FHR-101 | Ai | Recommend feed ration | Could have | [`FHR-101-recommend-feed-ration.md`](./ai/FHR-101-recommend-feed-ration.md) |
| FHR-102 | Ai | Predict sale weight | Could have | [`FHR-102-predict-sale-weight.md`](./ai/FHR-102-predict-sale-weight.md) |
| FHR-103 | Ai | Detect yield anomaly | Could have | [`FHR-103-detect-yield-anomaly.md`](./ai/FHR-103-detect-yield-anomaly.md) |
| FHR-104 | Ai | Expose prediction explanation | Could have | [`FHR-104-expose-prediction-explanation.md`](./ai/FHR-104-expose-prediction-explanation.md) |
| FHR-105 | Ai | Add natural-language assistant | Could have | [`FHR-105-add-natural-language-assistant.md`](./ai/FHR-105-add-natural-language-assistant.md) |
| FHR-106 | Qa Devops | Write pricing engine unit tests | Must have | [`FHR-106-write-pricing-engine-unit-tests.md`](./qa_devops/FHR-106-write-pricing-engine-unit-tests.md) |
| FHR-107 | Qa Devops | Write inventory ledger tests | Must have | [`FHR-107-write-inventory-ledger-tests.md`](./qa_devops/FHR-107-write-inventory-ledger-tests.md) |
| FHR-108 | Qa Devops | Test tenant RLS | Must have | [`FHR-108-test-tenant-rls.md`](./qa_devops/FHR-108-test-tenant-rls.md) |
| FHR-109 | Qa Devops | Test Cognito JWT validation | Must have | [`FHR-109-test-cognito-jwt-validation.md`](./qa_devops/FHR-109-test-cognito-jwt-validation.md) |
| FHR-110 | Qa Devops | Load test milk spike | Must have | [`FHR-110-load-test-milk-spike.md`](./qa_devops/FHR-110-load-test-milk-spike.md) |
| FHR-111 | Qa Devops | Test Kafka idempotency | Must have | [`FHR-111-test-kafka-idempotency.md`](./qa_devops/FHR-111-test-kafka-idempotency.md) |
| FHR-112 | Qa Devops | Test offline sync | Must have | [`FHR-112-test-offline-sync.md`](./qa_devops/FHR-112-test-offline-sync.md) |
| FHR-113 | Qa Devops | Test PDF reconciliation | Must have | [`FHR-113-test-pdf-reconciliation.md`](./qa_devops/FHR-113-test-pdf-reconciliation.md) |
| FHR-114 | Qa Devops | Document backup restore | Must have | [`FHR-114-document-backup-restore.md`](./qa_devops/FHR-114-document-backup-restore.md) |
| FHR-115 | Qa Devops | Create production monitoring | Must have | [`FHR-115-create-production-monitoring.md`](./qa_devops/FHR-115-create-production-monitoring.md) |
| FHR-116 | Qa Devops | Create release runbook | Must have | [`FHR-116-create-release-runbook.md`](./qa_devops/FHR-116-create-release-runbook.md) |

## Database Foundation Story Index

| ID | Epic | User Story | Priority | File |
|---|---|---|---|---|
| FHR-117 | Database Foundation | Set up Flyway database migration tooling | Must have | [`FHR-117-set-up-database-migration-tooling.md`](./database_foundation/FHR-117-set-up-database-migration-tooling.md) |
| FHR-118 | Database Foundation | Create tenants table | Must have | [`FHR-118-create-tenants-table.md`](./database_foundation/FHR-118-create-tenants-table.md) |
| FHR-119 | Database Foundation | Create tenant settings table | Must have | [`FHR-119-create-tenant-settings-table.md`](./database_foundation/FHR-119-create-tenant-settings-table.md) |
| FHR-120 | Database Foundation | Create subscription plans table | Must have | [`FHR-120-create-subscription-plans-table.md`](./database_foundation/FHR-120-create-subscription-plans-table.md) |
| FHR-121 | Database Foundation | Associate tenant with subscription | Must have | [`FHR-121-associate-tenant-with-subscription.md`](./database_foundation/FHR-121-associate-tenant-with-subscription.md) |
| FHR-122 | Database Foundation | Create users table | Must have | [`FHR-122-create-users-table.md`](./database_foundation/FHR-122-create-users-table.md) |
| FHR-123 | Database Foundation | Create roles table | Must have | [`FHR-123-create-roles-table.md`](./database_foundation/FHR-123-create-roles-table.md) |
| FHR-124 | Database Foundation | Create permissions table | Must have | [`FHR-124-create-permissions-table.md`](./database_foundation/FHR-124-create-permissions-table.md) |
| FHR-125 | Database Foundation | Create role-permission mapping | Must have | [`FHR-125-create-role-permission-mapping.md`](./database_foundation/FHR-125-create-role-permission-mapping.md) |
| FHR-126 | Database Foundation | Create tenant-user mapping | Must have | [`FHR-126-create-tenant-user-mapping.md`](./database_foundation/FHR-126-create-tenant-user-mapping.md) |
| FHR-127 | Database Foundation | Create sheds table | Must have | [`FHR-127-create-sheds-table.md`](./database_foundation/FHR-127-create-sheds-table.md) |
| FHR-128 | Database Foundation | Create animal batches table | Must have | [`FHR-128-create-animal-batches-table.md`](./database_foundation/FHR-128-create-animal-batches-table.md) |
| FHR-129 | Database Foundation | Create animals table | Must have | [`FHR-129-create-animals-table.md`](./database_foundation/FHR-129-create-animals-table.md) |
| FHR-130 | Database Foundation | Create animal lineage table | Must have | [`FHR-130-create-animal-lineage-table.md`](./database_foundation/FHR-130-create-animal-lineage-table.md) |
| FHR-131 | Database Foundation | Create weight records table | Must have | [`FHR-131-create-weight-records-table.md`](./database_foundation/FHR-131-create-weight-records-table.md) |
| FHR-132 | Database Foundation | Create health records table | Must have | [`FHR-132-create-health-records-table.md`](./database_foundation/FHR-132-create-health-records-table.md) |
| FHR-133 | Database Foundation | Create vaccination table | Must have | [`FHR-133-create-vaccination-table.md`](./database_foundation/FHR-133-create-vaccination-table.md) |
| FHR-134 | Database Foundation | Create breeding records table | Must have | [`FHR-134-create-breeding-records-table.md`](./database_foundation/FHR-134-create-breeding-records-table.md) |
| FHR-135 | Database Foundation | Create pregnancy records table | Must have | [`FHR-135-create-pregnancy-records-table.md`](./database_foundation/FHR-135-create-pregnancy-records-table.md) |
| FHR-136 | Database Foundation | Create milk collection session table | Must have | [`FHR-136-create-milk-collection-session-table.md`](./database_foundation/FHR-136-create-milk-collection-session-table.md) |
| FHR-137 | Database Foundation | Create milk entries table | Must have | [`FHR-137-create-milk-entries-table.md`](./database_foundation/FHR-137-create-milk-entries-table.md) |
| FHR-138 | Database Foundation | Create milk deliveries table | Must have | [`FHR-138-create-milk-deliveries-table.md`](./database_foundation/FHR-138-create-milk-deliveries-table.md) |
| FHR-139 | Database Foundation | Create milk invoices table | Must have | [`FHR-139-create-milk-invoices-table.md`](./database_foundation/FHR-139-create-milk-invoices-table.md) |
| FHR-140 | Database Foundation | Create meat sales table | Must have | [`FHR-140-create-meat-sales-table.md`](./database_foundation/FHR-140-create-meat-sales-table.md) |
| FHR-141 | Database Foundation | Create feed formulations table | Must have | [`FHR-141-create-feed-formulations-table.md`](./database_foundation/FHR-141-create-feed-formulations-table.md) |
| FHR-142 | Database Foundation | Create feed ingredients table | Must have | [`FHR-142-create-feed-ingredients-table.md`](./database_foundation/FHR-142-create-feed-ingredients-table.md) |
| FHR-143 | Database Foundation | Create feed distribution table | Must have | [`FHR-143-create-feed-distribution-table.md`](./database_foundation/FHR-143-create-feed-distribution-table.md) |
| FHR-144 | Database Foundation | Create inventory categories table | Must have | [`FHR-144-create-inventory-categories-table.md`](./database_foundation/FHR-144-create-inventory-categories-table.md) |
| FHR-145 | Database Foundation | Create inventory units table | Must have | [`FHR-145-create-inventory-units-table.md`](./database_foundation/FHR-145-create-inventory-units-table.md) |
| FHR-146 | Database Foundation | Create unit conversions table | Must have | [`FHR-146-create-unit-conversions-table.md`](./database_foundation/FHR-146-create-unit-conversions-table.md) |
| FHR-147 | Database Foundation | Create inventory items table | Must have | [`FHR-147-create-inventory-items-table.md`](./database_foundation/FHR-147-create-inventory-items-table.md) |
| FHR-148 | Database Foundation | Create inventory batches table | Must have | [`FHR-148-create-inventory-batches-table.md`](./database_foundation/FHR-148-create-inventory-batches-table.md) |
| FHR-149 | Database Foundation | Create inventory transactions table | Must have | [`FHR-149-create-inventory-transactions-table.md`](./database_foundation/FHR-149-create-inventory-transactions-table.md) |
| FHR-150 | Database Foundation | Create suppliers table | Must have | [`FHR-150-create-suppliers-table.md`](./database_foundation/FHR-150-create-suppliers-table.md) |
| FHR-151 | Database Foundation | Create purchase orders table | Must have | [`FHR-151-create-purchase-orders-table.md`](./database_foundation/FHR-151-create-purchase-orders-table.md) |
| FHR-152 | Database Foundation | Create purchase invoices table | Must have | [`FHR-152-create-purchase-invoices-table.md`](./database_foundation/FHR-152-create-purchase-invoices-table.md) |
| FHR-153 | Database Foundation | Create customers table | Must have | [`FHR-153-create-customers-table.md`](./database_foundation/FHR-153-create-customers-table.md) |
| FHR-154 | Database Foundation | Create payment transactions table | Must have | [`FHR-154-create-payment-transactions-table.md`](./database_foundation/FHR-154-create-payment-transactions-table.md) |
| FHR-155 | Database Foundation | Create notification table | Must have | [`FHR-155-create-notification-table.md`](./database_foundation/FHR-155-create-notification-table.md) |
| FHR-156 | Database Foundation | Create AI predictions table | Must have | [`FHR-156-create-ai-predictions-table.md`](./database_foundation/FHR-156-create-ai-predictions-table.md) |
| FHR-157 | Database Foundation | Create sync events table | Must have | [`FHR-157-create-sync-events-table.md`](./database_foundation/FHR-157-create-sync-events-table.md) |
| FHR-158 | Database Foundation | Create sync conflict table | Must have | [`FHR-158-create-sync-conflict-table.md`](./database_foundation/FHR-158-create-sync-conflict-table.md) |
| FHR-159 | Database Foundation | Create audit log table | Must have | [`FHR-159-create-audit-log-table.md`](./database_foundation/FHR-159-create-audit-log-table.md) |
| FHR-160 | Database Foundation | Configure RLS for all tenant tables | Must have | [`FHR-160-configure-rls-for-all-tenant-tables.md`](./database_foundation/FHR-160-configure-rls-for-all-tenant-tables.md) |
| FHR-161 | Database Foundation | Configure tenant indexes | Must have | [`FHR-161-configure-tenant-indexes.md`](./database_foundation/FHR-161-configure-tenant-indexes.md) |
| FHR-162 | Database Foundation | Configure database partitioning | Must have | [`FHR-162-configure-database-partitioning.md`](./database_foundation/FHR-162-configure-database-partitioning.md) |
| FHR-163 | Database Foundation | Create database seed scripts | Must have | [`FHR-163-create-database-seed-scripts.md`](./database_foundation/FHR-163-create-database-seed-scripts.md) |
| FHR-164 | Database Foundation | Create database backup policy | Must have | [`FHR-164-create-database-backup-policy.md`](./database_foundation/FHR-164-create-database-backup-policy.md) |
| FHR-165 | Database Foundation | Create schema health check | Must have | [`FHR-165-create-schema-health-check.md`](./database_foundation/FHR-165-create-schema-health-check.md) |
| FHR-166 | Database Foundation | Create table and column descriptions | Must have | [`FHR-166-create-table-and-column-descriptions.md`](./database_foundation/FHR-166-create-table-and-column-descriptions.md) |
