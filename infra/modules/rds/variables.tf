variable "project_name" {
  description = "Project name used for RDS resource names"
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
  description = "Private subnet IDs for the RDS subnet group"
  type        = list(string)
}

variable "ecs_security_group_id" {
  description = "ECS task security group allowed to connect to PostgreSQL"
  type        = string
}

variable "database_name" {
  description = "Initial PostgreSQL database name"
  type        = string
  default     = "herdpulse"
}

variable "master_username" {
  description = "PostgreSQL master username"
  type        = string
  default     = "herdpulse"
}

variable "instance_class" {
  description = "RDS PostgreSQL instance class"
  type        = string
  default     = "db.t3.micro"
}

variable "allocated_storage" {
  description = "Initial allocated storage in GiB"
  type        = number
  default     = 20
}

variable "max_allocated_storage" {
  description = "Maximum storage autoscaling in GiB"
  type        = number
  default     = 100
}

variable "multi_az" {
  description = "Deploy a Multi-AZ PostgreSQL instance"
  type        = bool
  default     = true
}

variable "backup_retention_days" {
  description = "Automated backup retention and PITR window in days"
  type        = number
  default     = 7

  validation {
    condition     = var.backup_retention_days >= 1 && var.backup_retention_days <= 35
    error_message = "backup_retention_days must be between 1 and 35."
  }
}

variable "deletion_protection" {
  description = "Prevent accidental RDS deletion"
  type        = bool
  default     = true
}

variable "kms_key_id" {
  description = "Optional customer-managed KMS key ARN for RDS storage encryption"
  type        = string
  default     = null
}

variable "tags" {
  description = "Additional AWS resource tags"
  type        = map(string)
  default     = {}
}
