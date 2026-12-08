variable "project_name" {
  description = "Project name used for document storage resource names"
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

variable "bucket_name" {
  description = "Optional globally unique bucket name; defaults to project/environment/account"
  type        = string
  default     = ""
}

variable "ecs_task_role_name" {
  description = "Optional ECS task role name for document object permissions"
  type        = string
  default     = ""
}

variable "infrequent_access_days" {
  description = "Days before tenant objects transition to STANDARD_IA"
  type        = number
  default     = 90
}

variable "glacier_days" {
  description = "Days before tenant objects transition to GLACIER_IR"
  type        = number
  default     = 365
}

variable "noncurrent_version_expiration_days" {
  description = "Days to retain noncurrent object versions"
  type        = number
  default     = 365
}

variable "tags" {
  description = "Additional AWS resource tags"
  type        = map(string)
  default     = {}
}
