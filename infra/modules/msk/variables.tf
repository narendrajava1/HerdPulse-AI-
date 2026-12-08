variable "project_name" {
  description = "Project name used for MSK resource names"
  type        = string

  validation {
    condition     = can(regex("^[a-z][a-z0-9-]{2,31}$", var.project_name))
    error_message = "project_name must contain 3-32 lowercase letters, numbers, or hyphens."
  }
}

variable "environment" {
  description = "Deployment environment"
  type        = string

  validation {
    condition     = contains(["dev", "staging", "prod"], var.environment)
    error_message = "environment must be dev, staging, or prod."
  }
}

variable "vpc_id" {
  description = "VPC ID"
  type        = string
}

variable "private_subnet_ids" {
  description = "Private subnet IDs; provide at least three across three AZs"
  type        = list(string)

  validation {
    condition     = length(var.private_subnet_ids) >= 3
    error_message = "MSK requires at least three private subnets across three AZs."
  }
}

variable "ecs_security_group_id" {
  description = "ECS task security group allowed to connect to MSK"
  type        = string
}

variable "kafka_version" {
  description = "Apache Kafka version"
  type        = string
  default     = "3.7.x"
}

variable "number_of_broker_nodes" {
  description = "Number of MSK broker nodes"
  type        = number
  default     = 3

  validation {
    condition     = var.number_of_broker_nodes >= 3 && var.number_of_broker_nodes <= 15
    error_message = "number_of_broker_nodes must be between 3 and 15."
  }
}

variable "broker_instance_type" {
  description = "MSK broker instance type"
  type        = string
  default     = "kafka.t3.small"
}

variable "broker_storage_gib" {
  description = "EBS storage per broker in GiB"
  type        = number
  default     = 100
}

variable "log_retention_days" {
  description = "MSK CloudWatch broker log retention"
  type        = number
  default     = 30
}

variable "tags" {
  description = "Additional AWS resource tags"
  type        = map(string)
  default     = {}
}
