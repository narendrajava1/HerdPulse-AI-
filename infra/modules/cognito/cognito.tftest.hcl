mock_provider "aws" {}

run "creates_web_and_pwa_clients" {
  command = plan

  variables {
    project_name      = "herdpulse"
    environment       = "dev"
    enable_mfa        = true
    web_callback_urls = ["https://dev.herdpulse.example/auth/callback"]
    web_logout_urls   = ["https://dev.herdpulse.example/"]
    pwa_callback_urls = ["https://dev.herdpulse.example/auth/callback"]
    pwa_logout_urls   = ["https://dev.herdpulse.example/"]
  }

  assert {
    condition     = aws_cognito_user_pool.this.name == "herdpulse-dev-users"
    error_message = "Cognito user pool name must include project and environment."
  }

  assert {
    condition     = contains(aws_cognito_user_pool_client.web.allowed_oauth_flows, "code")
    error_message = "Web app client must allow OAuth Authorization Code flow."
  }

  assert {
    condition     = contains(aws_cognito_user_pool_client.pwa.allowed_oauth_flows, "code")
    error_message = "PWA app client must allow OAuth Authorization Code flow."
  }

  assert {
    condition     = aws_cognito_user_pool_client.web.generate_secret == false
    error_message = "Browser app clients must not use a client secret."
  }

  assert {
    condition     = aws_cognito_user_pool_client.pwa.generate_secret == false
    error_message = "PWA app clients must not use a client secret."
  }
}
