mock_provider "aws" {
  mock_data "aws_caller_identity" {
    defaults = {
      account_id = "123456789012"
    }
  }
}

run "tenant_document_bucket_is_private" {
  command = plan

  variables {
    project_name = "herdpulse"
    environment  = "dev"
  }

  assert {
    condition     = aws_s3_bucket_versioning.documents.versioning_configuration[0].status == "Enabled"
    error_message = "Document bucket versioning must be enabled."
  }

  assert {
    condition     = aws_s3_bucket_public_access_block.documents.block_public_acls && aws_s3_bucket_public_access_block.documents.block_public_policy && aws_s3_bucket_public_access_block.documents.ignore_public_acls && aws_s3_bucket_public_access_block.documents.restrict_public_buckets
    error_message = "Document bucket public access must be fully blocked."
  }

  assert {
    condition     = one(one(aws_s3_bucket_server_side_encryption_configuration.documents.rule).apply_server_side_encryption_by_default).sse_algorithm == "aws:kms"
    error_message = "Document bucket must use KMS encryption."
  }

  assert {
    condition     = one(aws_s3_bucket_lifecycle_configuration.documents.rule).status == "Enabled"
    error_message = "Document lifecycle rules must be enabled."
  }
}
