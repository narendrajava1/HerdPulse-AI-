# FHR-149: Create inventory transactions table

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-149` |
| Epic | Database Foundation |
| Phase | Phase 1 — Multi-Tenant Database Foundation |
| Priority | Must have |
| Size | Small |
| Status | Backlog |
| Primary Actor | Database Engineer |

## User Story

**As a** database engineer,
**I want** to create inventory transactions table,
**so that** store immutable stock movements.

## Description

Store immutable stock movements.

## Table Details

| Item | Description |
|---|---|
| Table Name | `inventory_transactions` |
| Purpose | Store immutable stock movements. |
| Why Required | Creates the immutable ledger for stock-in, stock-out, adjustments, and transfers. |
| Key Columns | `id, tenant_id, inventory_item_id, batch_id, transaction_type, quantity, balance_after` |
| Tenant Isolation | Add `tenant_id` and PostgreSQL RLS policy where tenant-owned; no other tenant may read or mutate rows. |
| Relationships | Foreign keys should reference tenant, parent entity, or lookup tables only with valid tenant context. |

## Acceptance Criteria

- [ ] Every stock in, out, adjustment, and transfer is traceable.
- [ ] The schema includes `tenant_id` for tenant-owned records where applicable.
- [ ] Database changes are versioned and repeatable in a fresh environment.
- [ ] Invalid or conflicting records are rejected or safely handled.
- [ ] The migration and entity mapping have automated test coverage.

## Implementation Tasks

- [ ] Create inventory_transactions migration
- [ ] Add foreign-key and index constraints.
- [ ] Add Hibernate entity and repository mapping.
- [ ] Add API or seed/bootstrap handling where required.
- [ ] Verify PostgreSQL RLS behavior.
- [ ] Add unit or integration test coverage.

## Dependencies

- **Prerequisite:** Create inventory batches table
- **Implementation plan:** `././FEAHERD000IMPLEMENTATION_PLAN.md`
- **Technology reference:** `././TECH_STACK.md`

## Data and Security Considerations

- Every tenant-owned query must include or inherit `tenant_id` context.
- PostgreSQL RLS must remain enabled for tenant-owned tables.
- Redis and Kafka artifacts derived from this entity must use the tenant ID.
- Sensitive fields must be encrypted or excluded from logs where required.
- Audit records must identify actor, tenant, time, and mutation type.

## Definition of Done

- [ ] Flyway migration is immutable, versioned, and applies reproducibly.
- [ ] Entity mappings and constraints are complete.
- [ ] Tenant isolation is covered by integration tests.
- [ ] Indexes support required lookup patterns.
- [ ] Data seed behavior is documented.
- [ ] Code is peer reviewed and merged.
