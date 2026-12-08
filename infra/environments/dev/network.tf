module "network" {
  source = "../../modules/network"

  project_name = "herdpulse"
  environment  = "dev"
  vpc_cidr     = "10.20.0.0/16"

  tags = {
    Project = "HerdPulse-AI"
  }
}

output "network_vpc_id" {
  description = "Development VPC ID"
  value       = module.network.vpc_id
}

output "network_public_subnet_ids" {
  description = "Development public subnet IDs"
  value       = module.network.public_subnet_ids
}

output "network_private_subnet_ids" {
  description = "Development private subnet IDs"
  value       = module.network.private_subnet_ids
}
