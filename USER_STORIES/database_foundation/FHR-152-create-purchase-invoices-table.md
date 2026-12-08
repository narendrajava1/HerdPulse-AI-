# FHR-152: Create purchase invoices table

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-152` |
| Epic | Database Foundation |
| Phase | Phase 1 — Multi-Tenant Database Foundation |
| Priority | Must have |
| Size | Small |
| Status | Backlog |
| Primary Actor | Database Engineer |

## User Story

**As a** database engineer,
**I want** to create purchase invoices table,
**so that** store supplier bills and purchased lines.

## Description

Store supplier bills and purchased lines.

## Table Details

| Item | Description |
|---|---|
| Table Name | `purchase_invoices` |
| Purpose | Store supplier bills and purchased lines. |
| Why Required | Records supplier bills and links purchases to inventory and payable cost. |
| Key Columns | `id, tenant_id, supplier_id, purchase_order_id, invoice_number, invoice_date, total` |
| Tenant Isolation | Add `tenant_id` and PostgreSQL RLS policy where tenant-owned; no other tenant may read or mutate rows. |
| Relationships | Foreign keys should reference tenant, parent entity, or lookup tables only with valid tenant context. |

## Acceptance Criteria

- [ ] Vendor invoice cost feeds accounting and stock.
- [ ] The schema includes `tenant_id` for tenant-owned records where applicable.
- [ ] Database changes are versioned and repeatable in a fresh environment.
- [ ] Invalid or conflicting records are rejected or safely handled.
- [ ] The migration and entity mapping have automated test coverage.

## Implementation Tasks

- [ ] Create purchase_invoices migration
- [ ] Add foreign-key and index constraints.
- [ ] Add Hibernate entity and repository mapping.
- [ ] Add API or seed/bootstrap handling where required.
- [ ] Verify PostgreSQL RLS behavior.
- [ ] Add unit or integration test coverage.

## Dependencies

- **Prerequisite:** Create purchase orders table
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
