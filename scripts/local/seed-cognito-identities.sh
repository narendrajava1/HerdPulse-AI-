#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/../.." && pwd)"

IDENTITY_URL="${IDENTITY_URL:-http://localhost:${IDENTITY_PORT:-8180}}"
REALM="${IDENTITY_REALM:-herdpulse}"
ADMIN_USERNAME="${KEYCLOAK_ADMIN:-admin}"
ADMIN_PASSWORD="${KEYCLOAK_ADMIN_PASSWORD:-admin}"
REALM_FILE="${REALM_FILE:-${REPO_ROOT}/infra/local/keycloak/realm-herdpulse.json}"

if ! command -v curl >/dev/null 2>&1; then
    echo "curl is required" >&2
    exit 1
fi
if ! command -v jq >/dev/null 2>&1; then
    echo "jq is required" >&2
    exit 1
fi
if [ ! -f "$REALM_FILE" ]; then
    echo "Realm file not found: ${REALM_FILE}" >&2
    exit 1
fi

echo "Waiting for ${IDENTITY_URL}/realms/${REALM} ..."
ready=""
for _ in $(seq 1 60); do
    if curl -fsS "${IDENTITY_URL}/realms/${REALM}/.well-known/openid-configuration" >/dev/null 2>&1; then
        ready="yes"
        break
    fi
    sleep 2
done
if [ -z "$ready" ]; then
    echo "Identity service did not become ready at ${IDENTITY_URL}" >&2
    exit 1
fi

echo "Requesting admin token..."
admin_token=$(curl -fsS -X POST "${IDENTITY_URL}/realms/master/protocol/openid-connect/token" \
    -H "Content-Type: application/x-www-form-urlencoded" \
    --data-urlencode "client_id=admin-cli" \
    --data-urlencode "grant_type=password" \
    --data-urlencode "username=${ADMIN_USERNAME}" \
    --data-urlencode "password=${ADMIN_PASSWORD}" | jq -r '.access_token // empty')

if [ -z "$admin_token" ]; then
    echo "Could not obtain a Keycloak admin token" >&2
    exit 1
fi

echo "Seeding identities from ${REALM_FILE} ..."
while IFS= read -r username; do
    user_json=$(jq -c --arg username "$username" '.users[] | select(.username == $username)' "$REALM_FILE")
    email=$(jq -r '.email' <<<"$user_json")

    existing=$(curl -fsS -G "${IDENTITY_URL}/admin/realms/${REALM}/users" \
        -H "Authorization: Bearer ${admin_token}" \
        --data-urlencode "email=${email}" \
        --data-urlencode "exact=true")

    user_id=$(jq -r '.[0].id // empty' <<<"$existing")

    if [ -z "$user_id" ]; then
        curl -fsS -o /dev/null -X POST "${IDENTITY_URL}/admin/realms/${REALM}/users" \
            -H "Authorization: Bearer ${admin_token}" \
            -H "Content-Type: application/json" \
            -d "$user_json"
        action="created"
    else
        update_json=$(jq -c 'del(.credentials)' <<<"$user_json")
        curl -fsS -o /dev/null -X PUT "${IDENTITY_URL}/admin/realms/${REALM}/users/${user_id}" \
            -H "Authorization: Bearer ${admin_token}" \
            -H "Content-Type: application/json" \
            -d "$update_json"
        credential=$(jq -c '.credentials[0]' <<<"$user_json")
        curl -fsS -o /dev/null -X PUT "${IDENTITY_URL}/admin/realms/${REALM}/users/${user_id}/reset-password" \
            -H "Authorization: Bearer ${admin_token}" \
            -H "Content-Type: application/json" \
            -d "$credential"
        action="updated"
    fi

    password=$(jq -r '.credentials[0].value' <<<"$user_json")
    expected_tenant=$(jq -r '.attributes.tenant_id[0]' <<<"$user_json")
    expected_role=$(jq -r '.attributes.role[0]' <<<"$user_json")

    token_response=$(curl -sS -X POST "${IDENTITY_URL}/realms/${REALM}/protocol/openid-connect/token" \
        -H "Content-Type: application/x-www-form-urlencoded" \
        --data-urlencode "client_id=herdpulse-api" \
        --data-urlencode "grant_type=password" \
        --data-urlencode "username=${email}" \
        --data-urlencode "password=${password}")

    access_token=$(jq -r '.access_token // empty' <<<"$token_response")
    if [ -z "$access_token" ]; then
        error=$(jq -r '.error_description // .error // "unknown error"' <<<"$token_response")
        echo "  ${email}: token request failed (${error})" >&2
        exit 1
    fi

    claims=$(jq -r '.access_token | split(".")[1] | gsub("-"; "+") | gsub("_"; "/") | @base64d | fromjson' <<<"$token_response")
    actual_tenant=$(jq -r '.tenant_id // empty' <<<"$claims")
    actual_role=$(jq -r '.role // empty' <<<"$claims")

    if [ "$actual_tenant" != "$expected_tenant" ] || [ "$actual_role" != "$expected_role" ]; then
        echo "  ${email}: claim mismatch (tenant=${actual_tenant:-missing}, role=${actual_role:-missing})" >&2
        exit 1
    fi

    printf '  %-9s %-38s %-16s %s\n' "$action" "$email" "$actual_role" "$actual_tenant"
done < <(jq -r '.users[].username' "$REALM_FILE")

echo "All local identities can obtain JWTs with tenant_id and role claims."
