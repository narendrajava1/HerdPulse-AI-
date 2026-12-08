terraform {
  required_version = ">= 1.7.0"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }
}

provider "aws" {
  region = var.aws_region
}

module "remote_state" {
  source = "./remote-state"

  project_name = var.project_name
  environment  = var.environment
  tags = {
    Project = "HerdPulse-AI"
  }
}

output "state_bucket_name" {
  value = module.remote_state.state_bucket_name
}

output "lock_table_name" {
  value = module.remote_state.lock_table_name
}
