output "state_bucket_name" {
  description = "S3 bucket for Terraform state"
  value       = aws_s3_bucket.terraform_state.bucket
}

output "state_bucket_arn" {
  description = "S3 bucket ARN"
  value       = aws_s3_bucket.terraform_state.arn
}

output "state_kms_key_arn" {
  description = "KMS key ARN used to encrypt state"
  value       = aws_kms_key.terraform_state.arn
}

output "lock_table_name" {
  description = "DynamoDB table used for Terraform state locking"
  value       = aws_dynamodb_table.terraform_locks.name
}

output "lock_table_arn" {
  description = "DynamoDB lock table ARN"
  value       = aws_dynamodb_table.terraform_locks.arn
}

output "bucket_versioning_status" {
  description = "S3 state bucket versioning status"
  value       = aws_s3_bucket_versioning.terraform_state.versioning_configuration[0].status
}

output "bucket_encryption_algorithm" {
  description = "S3 state bucket encryption algorithm"
  value       = one(one(aws_s3_bucket_server_side_encryption_configuration.terraform_state.rule).apply_server_side_encryption_by_default).sse_algorithm
}

output "kms_key_rotation_enabled" {
  description = "Whether KMS key rotation is enabled"
  value       = aws_kms_key.terraform_state.enable_key_rotation
}

output "public_access_blocked" {
  description = "Whether all S3 public access block controls are enabled"
  value       = aws_s3_bucket_public_access_block.terraform_state.block_public_acls && aws_s3_bucket_public_access_block.terraform_state.block_public_policy && aws_s3_bucket_public_access_block.terraform_state.ignore_public_acls && aws_s3_bucket_public_access_block.terraform_state.restrict_public_buckets
}

output "lock_table_hash_key" {
  description = "DynamoDB lock table partition key"
  value       = aws_dynamodb_table.terraform_locks.hash_key
}
