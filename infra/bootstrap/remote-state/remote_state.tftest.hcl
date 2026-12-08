mock_provider "aws" {}

run "remote_state_resources_are_secure" {
  command = plan

  variables {
    project_name = "herdpulse"
    environment  = "dev"
  }

  assert {
    condition     = module.remote_state.bucket_versioning_status == "Enabled"
    error_message = "Terraform state bucket versioning must be enabled."
  }

  assert {
    condition     = module.remote_state.bucket_encryption_algorithm == "aws:kms"
    error_message = "Terraform state bucket must use KMS encryption."
  }

  assert {
    condition     = module.remote_state.public_access_blocked
    error_message = "Terraform state bucket public access must be blocked."
  }

  assert {
    condition     = module.remote_state.kms_key_rotation_enabled
    error_message = "Terraform state KMS key rotation must be enabled."
  }

  assert {
    condition     = module.remote_state.lock_table_hash_key == "LockID"
    error_message = "Terraform lock table must use LockID as the partition key."
  }
}
