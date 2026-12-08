module "msk" {
  source = "../../modules/msk"

  project_name          = "herdpulse"
  environment           = "dev"
  vpc_id                = module.network.vpc_id
  private_subnet_ids    = module.network.private_subnet_ids
  ecs_security_group_id = module.ecs.ecs_security_group_id

  kafka_version          = "3.7.x"
  number_of_broker_nodes = 3
  broker_instance_type   = "kafka.t3.small"
  broker_storage_gib     = 100

  tags = {
    Project = "HerdPulse-AI"
  }
}

output "msk_cluster_arn" {
  description = "Development Amazon MSK cluster ARN"
  value       = module.msk.cluster_arn
}

output "msk_bootstrap_brokers_tls" {
  description = "Development MSK TLS bootstrap brokers"
  value       = module.msk.bootstrap_brokers_tls
}
