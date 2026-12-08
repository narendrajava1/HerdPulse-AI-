module "rds" {
  source = "../../modules/rds"

  project_name          = "herdpulse"
  environment           = "dev"
  vpc_id                = module.network.vpc_id
  private_subnet_ids    = module.network.private_subnet_ids
  ecs_security_group_id = module.ecs.ecs_security_group_id

  instance_class        = "db.t3.micro"
  allocated_storage     = 20
  max_allocated_storage = 100
  multi_az              = true
  backup_retention_days = 7
  deletion_protection   = true

  tags = {
    Project = "HerdPulse-AI"
  }
}

output "rds_postgres_endpoint" {
  description = "Development PostgreSQL endpoint"
  value       = module.rds.endpoint
}

output "rds_postgres_secret_arn" {
  description = "Development PostgreSQL Secrets Manager secret ARN"
  value       = module.rds.secret_arn
}
