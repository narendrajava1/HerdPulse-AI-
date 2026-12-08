#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/../.." && pwd)"

IDENTITY_URL="${IDENTITY_URL:-http://localhost:${IDENTITY_PORT:-8180}}"
REALM="${IDENTITY_REALM:-herdpulse}"
REALM_FILE="${REALM_FILE:-${REPO_ROOT}/infra/local/keycloak/realm-herdpulse.json}"

email="${1:-}"
if [ -z "$email" ]; then
    echo "Usage: $0 <email>" >&2
    echo "Example: $0 owner@herdpulse.local" >&2
    exit 1
fi

if ! command -v jq >/dev/null 2>&1; then
    echo "jq is required" >&2
    exit 1
fi

password="${LOCAL_IDENTITY_PASSWORD:-}"
if [ -z "$password" ]; then
    password=$(jq -r --arg email "$email" '.users[] | select(.email == $email) | .credentials[0].value // empty' "$REALM_FILE")
fi
if [ -z "$password" ]; then
    echo "No local identity found for ${email} in ${REALM_FILE}" >&2
    exit 1
fi

response=$(curl -fsS -X POST "${IDENTITY_URL}/realms/${REALM}/protocol/openid-connect/token" \
    -H "Content-Type: application/x-www-form-urlencoded" \
    --data-urlencode "client_id=herdpulse-api" \
    --data-urlencode "grant_type=password" \
    --data-urlencode "username=${email}" \
    --data-urlencode "password=${password}")

jq -r '.access_token' <<<"$response"
