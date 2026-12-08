variable "project_name" {
  description = "Project name used for Cognito resource naming"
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

variable "enable_mfa" {
  description = "Enable optional MFA for users"
  type        = bool
  default     = true
}

variable "web_callback_urls" {
  description = "OAuth callback URLs for the web application"
  type        = list(string)
  default     = []
}

variable "web_logout_urls" {
  description = "OAuth logout URLs for the web application"
  type        = list(string)
  default     = []
}

variable "pwa_callback_urls" {
  description = "OAuth callback URLs for the PWA/mobile application"
  type        = list(string)
  default     = []
}

variable "pwa_logout_urls" {
  description = "OAuth logout URLs for the PWA/mobile application"
  type        = list(string)
  default     = []
}

variable "tags" {
  description = "Additional AWS resource tags"
  type        = map(string)
  default     = {}
}
