def lambda_handler(event, context):
    claims = event["request"]["userAttributes"]

    tenant_id = claims.get("custom:tenant_id")
    role = claims.get("custom:role")

    override = event["response"]["claimsAndScopeOverrideDetails"]

    if tenant_id:
        override["idTokenGeneration"]["claimsToAddOrOverride"]["tenant_id"] = tenant_id
        override["accessTokenGeneration"]["claimsToAddOrOverride"]["tenant_id"] = tenant_id

    if role:
        override["idTokenGeneration"]["claimsToAddOrOverride"]["role"] = role
        override["accessTokenGeneration"]["claimsToAddOrOverride"]["role"] = role

    return event
