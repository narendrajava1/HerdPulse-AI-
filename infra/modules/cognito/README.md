# Cognito Terraform Module

Creates one Cognito User Pool with:

- Email-based usernames
- Separate web and PWA app clients
- OAuth 2.0 Authorization Code + PKCE support
- Optional MFA
- Verified-email recovery
- Cognito custom attributes: `tenant_id` and `role`

Outputs include User Pool ID, issuer URL, web client ID, PWA client ID, and all app client IDs.
