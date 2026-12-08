output "alb_dns_name" {
  description = "Application load balancer DNS name"
  value       = aws_lb.app.dns_name
}

output "alb_arn" {
  description = "Application load balancer ARN"
  value       = aws_lb.app.arn
}

output "ecr_repository_url" {
  description = "API container repository URL"
  value       = aws_ecr_repository.app.repository_url
}

output "ecs_cluster_name" {
  description = "ECS cluster name"
  value       = aws_ecs_cluster.app.name
}

output "ecs_service_name" {
  description = "ECS service name"
  value       = aws_ecs_service.app.name
}

output "ecs_security_group_id" {
  description = "Security group attached to ECS tasks"
  value       = aws_security_group.ecs.id
}

output "ecs_task_role_arn" {
  description = "IAM role ARN used by the API task"
  value       = aws_iam_role.task.arn
}

output "ecs_task_role_name" {
  description = "IAM role name used by the API task"
  value       = aws_iam_role.task.name
}
