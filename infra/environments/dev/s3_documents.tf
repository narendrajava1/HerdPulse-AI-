module "s3_documents" {
  source = "../../modules/s3-documents"

  project_name       = "herdpulse"
  environment        = "dev"
  ecs_task_role_name = module.ecs.ecs_task_role_name

  infrequent_access_days             = 90
  glacier_days                       = 365
  noncurrent_version_expiration_days = 365

  tags = {
    Project = "HerdPulse-AI"
  }
}

output "s3_documents_bucket_name" {
  description = "Development tenant document bucket name"
  value       = module.s3_documents.bucket_name
}

output "s3_documents_tenant_prefix" {
  description = "Tenant-partitioned document key pattern"
  value       = module.s3_documents.tenant_key_prefix
}
