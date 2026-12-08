variable "aws_region" {
  description = "AWS region"
  type        = string
  default     = "ap-south-1"
}

variable "project_name" {
  description = "Project name used in state resource names"
  type        = string
  default     = "herdpulse"
}

variable "environment" {
  description = "Deployment environment"
  type        = string
  default     = "dev"
}
