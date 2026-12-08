# Amazon MSK module

Creates a private, three-broker Amazon MSK cluster across three supplied private subnets. Broker traffic uses TLS on port 9094 and AWS IAM on port 9098, KMS encryption is enabled at rest and in transit, public access is disabled, and broker logs are sent to CloudWatch.

The module exposes TLS and SASL/IAM bootstrap broker strings for Spring Kafka and consumer configuration.
