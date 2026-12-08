# Tenant document S3 module

Creates a private, tenant-partitioned S3 document bucket with KMS encryption, versioning, public-access blocking, bucket-owner ownership controls, HTTPS-only and encrypted-upload policies, lifecycle transitions, and optional ECS task-role IAM permissions.

Object keys must use this pattern:

```text
tenants/<verified-tenant-id>/documents/<object-id>/<filename>
```

The application must derive `verified-tenant-id` from the authenticated JWT/Cognito claims, validate it as an allowlisted tenant ID, and never accept it as a raw client-supplied key prefix. Generate short-lived S3 presigned URLs from the backend with `GetObject` or `PutObject` for that exact tenant prefix. Reject mismatched tenant prefixes and emit an audit record for successful uploads/downloads/deletes.

Example presign flow:

1. Authorize the authenticated user's tenant and requested operation.
2. Build `tenants/<tenant_id>/documents/<object_id>/<safe_filename>`.
3. Call S3 with a short expiry (for example, 5 minutes).
4. Return the signed URL only to the authorized user; do not return direct bucket credentials.
