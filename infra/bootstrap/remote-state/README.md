# Remote Terraform state bootstrap

Creates the encrypted S3 state bucket, KMS key, and DynamoDB lock table for the HerdPulse AWS environments.

This bootstrap is intentionally applied before environment backends are initialized. Run it once per account/environment, then use `infra/environments/dev/backend.hcl.example` as a template.

```bash
terraform -chdir=infra/bootstrap fmt
terraform -chdir=infra/bootstrap init
terraform -chdir=infra/bootstrap apply
terraform -chdir=infra/environments/dev init -backend-config=backend.hcl
```

The backend configuration uses S3 state encryption and DynamoDB locking. State bucket versioning, public-access blocking, and KMS key rotation are enabled.
