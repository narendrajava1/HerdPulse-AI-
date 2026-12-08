import importlib.util
from pathlib import Path

path = Path(__file__).parent / "lambda" / "pre_token_generation.py"
spec = importlib.util.spec_from_file_location("pre_token_generation", path)
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)


def test_adds_tenant_and_role_claims():
    event = {
        "request": {"userAttributes": {"custom:tenant_id": "tenant-123", "custom:role": "FARM_OWNER"}},
        "response": {"claimsAndScopeOverrideDetails": {
            "idTokenGeneration": {"claimsToAddOrOverride": {}},
            "accessTokenGeneration": {"claimsToAddOrOverride": {}},
        }},
    }

    result = module.lambda_handler(event, None)
    assert result["response"]["claimsAndScopeOverrideDetails"]["idTokenGeneration"]["claimsToAddOrOverride"]["tenant_id"] == "tenant-123"
    assert result["response"]["claimsAndScopeOverrideDetails"]["accessTokenGeneration"]["claimsToAddOrOverride"]["role"] == "FARM_OWNER"


def test_ignores_missing_claim_attributes():
    event = {
        "request": {"userAttributes": {}},
        "response": {"claimsAndScopeOverrideDetails": {
            "idTokenGeneration": {"claimsToAddOrOverride": {}},
            "accessTokenGeneration": {"claimsToAddOrOverride": {}},
        }},
    }

    result = module.lambda_handler(event, None)
    assert result["response"]["claimsAndScopeOverrideDetails"]["idTokenGeneration"]["claimsToAddOrOverride"] == {}
