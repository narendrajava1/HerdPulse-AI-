# ElastiCache Redis module

Creates a private Redis 7 replication group with authentication, at-rest and in-transit encryption, ECS security-group ingress on port 6379, private subnets, automatic failover, snapshots, and a Secrets Manager auth-token secret.

The module outputs both primary and reader endpoints. Applications should use tenant-prefixed keys and clear tenant-specific values on eviction or revocation; Redis key isolation alone does not replace application authorization.
