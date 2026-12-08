output "endpoint" {
  description = "PostgreSQL RDS endpoint"
  value       = aws_db_instance.postgres.address
}

output "port" {
  description = "PostgreSQL RDS port"
  value       = aws_db_instance.postgres.port
}

output "database_name" {
  description = "Initial PostgreSQL database name"
  value       = aws_db_instance.postgres.db_name
}

output "secret_arn" {
  description = "Secrets Manager ARN containing PostgreSQL credentials"
  value       = aws_secretsmanager_secret.postgres.arn
}

output "security_group_id" {
  description = "PostgreSQL security group ID"
  value       = aws_security_group.postgres.id
}

output "instance_arn" {
  description = "RDS PostgreSQL instance ARN"
  value       = aws_db_instance.postgres.arn
}
