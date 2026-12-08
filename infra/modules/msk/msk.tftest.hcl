mock_provider "aws" {}

run "msk_is_encrypted_three_broker" {
  command = plan

  variables {
    project_name          = "herdpulse"
    environment           = "dev"
    vpc_id                = "vpc-123456"
    private_subnet_ids    = ["subnet-private-a", "subnet-private-b", "subnet-private-c"]
    ecs_security_group_id = "sg-ecs"
  }

  assert {
    condition     = aws_msk_cluster.this.number_of_broker_nodes == 3
    error_message = "MSK must deploy three broker nodes by default."
  }

  assert {
    condition     = one(one(aws_msk_cluster.this.encryption_info).encryption_in_transit).client_broker == "TLS" && one(one(aws_msk_cluster.this.encryption_info).encryption_in_transit).in_cluster
    error_message = "MSK client and inter-broker traffic must use TLS."
  }

  assert {
    condition     = one(one(aws_msk_cluster.this.client_authentication).sasl).iam
    error_message = "MSK must enable AWS IAM authentication."
  }

  assert {
    condition     = aws_kms_key.msk.enable_key_rotation
    error_message = "The MSK KMS key must have key rotation enabled."
  }
}
