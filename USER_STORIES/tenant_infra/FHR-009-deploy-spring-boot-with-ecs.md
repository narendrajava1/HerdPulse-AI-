# FHR-009: Deploy Spring Boot with ECS

## Story Metadata

| Field | Value |
|---|---|
| Story ID | `FHR-009` |
| Epic | Tenant Infra |
| Phase | Phase 1 — Foundation |
| Priority | Must have |
| Size | Small |
| Status | In Review |
| Primary Actor | Farm Worker |

## User Story

**As a** authorized farm user,
**I want** to deploy spring boot with ecs,
**so that** run the API on ECS Fargate through Terraform.

## Description

Run the API on ECS Fargate through Terraform.

## Acceptance Criteria

- [ ] A versioned API container is reachable through an ALB.

- [ ] The operation is restricted to the current authenticated tenant.
- [ ] Invalid input returns a clear, testable error.
- [ ] Successful changes create an auditable record where applicable.

## Implementation Tasks

- [x] Create ECS task and service module.
- [x] Create public ALB and private ECS task networking.
- [x] Create task and execution IAM roles.
- [x] Add Secrets Manager injection and CloudWatch logs.
- [x] Add Spring Boot Docker image configuration and actuator health check.
- [ ] Add backend validation and authorization (Spring Security remains application-owned).
- [ ] Add React UI or API handling (not applicable; no frontend invented).
- [x] Add Terraform plan coverage for Fargate networking and health checks.

## Dependencies

- **Prerequisite:** Reusable Terraform modules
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

Added a reusable ECS Fargate module for the Spring Boot API with an application load balancer, private ECS tasks, target health checks on `/actuator/health`, ECR image hosting, task and execution IAM roles, Secrets Manager injection, CloudWatch logging, and Container Insights. Added a multi-stage backend Dockerfile that builds the existing Spring Boot JAR without changing the Maven dependency graph or inventing a frontend.
