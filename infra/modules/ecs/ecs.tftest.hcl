mock_provider "aws" {}

run "ecs_api_plan" {
  command = plan

  variables {
    project_name       = "herdpulse"
    environment        = "dev"
    aws_region         = "ap-south-1"
    vpc_id             = "vpc-123456"
    public_subnet_ids  = ["subnet-public-a", "subnet-public-b", "subnet-public-c"]
    private_subnet_ids = ["subnet-private-a", "subnet-private-b", "subnet-private-c"]
  }

  assert {
    condition     = aws_ecs_service.app.launch_type == "FARGATE"
    error_message = "The API service must run on ECS Fargate."
  }

  assert {
    condition     = aws_lb_target_group.app.health_check[0].path == "/actuator/health"
    error_message = "The ALB must check the Spring Boot actuator health endpoint."
  }

  assert {
    condition     = aws_ecs_service.app.network_configuration[0].assign_public_ip == false
    error_message = "ECS tasks must remain private."
  }

  assert {
    condition     = aws_ecs_task_definition.app.network_mode == "awsvpc"
    error_message = "The ECS task must use awsvpc networking."
  }
}
