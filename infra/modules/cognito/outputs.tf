output "user_pool_id" {
  description = "Cognito User Pool ID"
  value       = aws_cognito_user_pool.this.id
}

output "user_pool_arn" {
  description = "Cognito User Pool ARN"
  value       = aws_cognito_user_pool.this.arn
}

output "issuer_url" {
  description = "OIDC issuer URL for JWT validation"
  value       = "https://cognito-idp.${data.aws_region.current.name}.amazonaws.com/${aws_cognito_user_pool.this.id}"
}

output "web_client_id" {
  description = "Cognito app client ID for React web"
  value       = aws_cognito_user_pool_client.web.id
}

output "pwa_client_id" {
  description = "Cognito app client ID for PWA/mobile"
  value       = aws_cognito_user_pool_client.pwa.id
}

output "pre_token_lambda_arn" {
  description = "Pre-token Cognito custom-claims Lambda ARN"
  value       = aws_lambda_function.pre_token_generation.arn
}

output "app_client_ids" {
  description = "All Cognito app client IDs"
  value = {
    web = aws_cognito_user_pool_client.web.id
    pwa = aws_cognito_user_pool_client.pwa.id
  }
}

data "aws_region" "current" {}
