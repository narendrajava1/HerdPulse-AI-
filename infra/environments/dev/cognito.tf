module "cognito" {
  source = "../../modules/cognito"

  project_name = "herdpulse"
  environment  = "dev"
  enable_mfa   = false

  web_callback_urls = ["http://localhost:3000/auth/callback"]
  web_logout_urls   = ["http://localhost:3000/"]
  pwa_callback_urls = ["http://localhost:3000/auth/callback"]
  pwa_logout_urls   = ["http://localhost:3000/"]

  tags = {
    Project = "HerdPulse-AI"
  }
}

output "cognito_user_pool_id" {
  value = module.cognito.user_pool_id
}

output "cognito_issuer_url" {
  value = module.cognito.issuer_url
}

output "cognito_web_client_id" {
  value = module.cognito.web_client_id
}

output "cognito_pwa_client_id" {
  value = module.cognito.pwa_client_id
}
