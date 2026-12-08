# ECS Fargate API module

Deploys the HerdPulse Spring Boot API behind an Application Load Balancer on ECS Fargate. It provisions an ECR repository, ECS cluster, task and service, execution/task IAM roles, private-task security group, public ALB security group, CloudWatch logs, secrets injection, and an actuator health check.

Build and push the versioned image before updating the ECS service:

```bash
docker build -t herdpulse-api backend
aws ecr get-login-password --region ap-south-1 | docker login --username AWS --password-stdin <account>.dkr.ecr.ap-south-1.amazonaws.com
docker tag herdpulse-api:latest <ecr_repository_url>:<git-sha>
docker push <ecr_repository_url>:<git-sha>
```

Set `container_image` to the immutable image tag for production deployments.
