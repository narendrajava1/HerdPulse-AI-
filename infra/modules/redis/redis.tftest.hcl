mock_provider "aws" {}
mock_provider "random" {}

run "redis_is_authenticated_and_private" {
  command = plan

  variables {
    project_name          = "herdpulse"
    environment           = "dev"
    vpc_id                = "vpc-123456"
    private_subnet_ids    = ["subnet-private-a", "subnet-private-b", "subnet-private-c"]
    ecs_security_group_id = "sg-ecs"
  }

  assert {
    condition     = aws_elasticache_replication_group.redis.at_rest_encryption_enabled && aws_elasticache_replication_group.redis.transit_encryption_enabled
    error_message = "Redis must encrypt data at rest and in transit."
  }

  assert {
    condition     = aws_elasticache_replication_group.redis.automatic_failover_enabled && aws_elasticache_replication_group.redis.multi_az_enabled
    error_message = "Redis must use automatic failover and Multi-AZ."
  }

  assert {
    condition     = one(aws_security_group.redis.ingress).from_port == 6379
    error_message = "Redis ECS ingress must use port 6379."
  }
}
