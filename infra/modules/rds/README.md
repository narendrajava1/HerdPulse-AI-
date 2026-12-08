# RDS PostgreSQL module

Creates a private PostgreSQL 16 RDS instance with Multi-AZ deployment, gp3 storage encryption, TLS enforcement, automated backups and point-in-time recovery, CloudWatch exports, Performance Insights, a private security group, and a Secrets Manager credential secret.

The ECS security group is the only application security group allowed to connect on port 5432. The generated master password is stored in Secrets Manager and should be injected into the ECS task rather than copied into environment variables or source code.
