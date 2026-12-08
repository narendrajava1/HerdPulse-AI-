module "ecs" {
  source = "../../modules/ecs"

  project_name       = "herdpulse"
  environment        = "dev"
  aws_region         = var.aws_region
  vpc_id             = module.network.vpc_id
  public_subnet_ids  = module.network.public_subnet_ids
  private_subnet_ids = module.network.private_subnet_ids
  container_port     = 8080
  desired_count      = 2

  environment_variables = {
    SPRING_PROFILES_ACTIVE = "dev"
  }

  tags = {
    Project = "HerdPulse-AI"
  }
}

output "ecs_api_alb_dns_name" {
  description = "Development API load balancer DNS name"
  value       = module.ecs.alb_dns_name
}

output "ecs_ecr_repository_url" {
  description = "Development API container repository URL"
  value       = module.ecs.ecr_repository_url
}

output "ecs_task_role_arn" {
  description = "Development ECS application task role ARN"
  value       = module.ecs.ecs_task_role_arn
}
