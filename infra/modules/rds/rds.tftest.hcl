mock_provider "aws" {}
mock_provider "random" {}

run "postgres_16_is_private_and_recoverable" {
  command = plan

  variables {
    project_name          = "herdpulse"
    environment           = "dev"
    vpc_id                = "vpc-123456"
    private_subnet_ids    = ["subnet-private-a", "subnet-private-b", "subnet-private-c"]
    ecs_security_group_id = "sg-ecs"
  }

  assert {
    condition     = aws_db_instance.postgres.engine == "postgres" && aws_db_instance.postgres.engine_version == "16"
    error_message = "RDS must use PostgreSQL 16."
  }

  assert {
    condition     = aws_db_instance.postgres.multi_az && aws_db_instance.postgres.storage_encrypted && !aws_db_instance.postgres.publicly_accessible
    error_message = "RDS must be Multi-AZ, encrypted, and private."
  }

  assert {
    condition     = aws_db_instance.postgres.backup_retention_period >= 7
    error_message = "RDS must retain backups for at least seven days."
  }

  assert {
    condition     = aws_db_parameter_group.postgres.family == "postgres16"
    error_message = "The PostgreSQL parameter group must match PostgreSQL 16."
  }
}
