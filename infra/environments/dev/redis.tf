module "redis" {
  source = "../../modules/redis"

  project_name          = "herdpulse"
  environment           = "dev"
  vpc_id                = module.network.vpc_id
  private_subnet_ids    = module.network.private_subnet_ids
  ecs_security_group_id = module.ecs.ecs_security_group_id

  engine_version          = "7.1"
  node_type               = "cache.t3.micro"
  num_cache_clusters      = 2
  snapshot_retention_days = 7

  tags = {
    Project = "HerdPulse-AI"
  }
}

output "redis_primary_endpoint" {
  description = "Development Redis primary endpoint"
  value       = module.redis.primary_endpoint
}

output "redis_secret_arn" {
  description = "Development Redis Secrets Manager secret ARN"
  value       = module.redis.secret_arn
}
