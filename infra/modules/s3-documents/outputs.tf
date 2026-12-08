output "bucket_name" {
  description = "Tenant document bucket name"
  value       = aws_s3_bucket.documents.bucket
}

output "bucket_arn" {
  description = "Tenant document bucket ARN"
  value       = aws_s3_bucket.documents.arn
}

output "kms_key_arn" {
  description = "KMS key ARN used for document encryption"
  value       = aws_kms_key.documents.arn
}

output "tenant_key_prefix" {
  description = "S3 key prefix pattern used for tenant isolation"
  value       = "tenants/<tenant-id>/documents/<object-id>"
}
