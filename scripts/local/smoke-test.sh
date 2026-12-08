#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/../.."

echo "Validating Compose configuration..."
docker compose config --quiet

echo "Starting core services..."
docker compose up -d postgres redis redpanda identity

for service in postgres redis redpanda identity; do
    for _ in $(seq 1 60); do
        status=$(docker inspect --format '{{.State.Health.Status}}' "herdpulse-${service}" 2>/dev/null || true)
        if [ "$status" = "healthy" ]; then
            break
        fi
        sleep 2
    done
    if [ "$status" != "healthy" ]; then
        echo "Service ${service} did not become healthy" >&2
        exit 1
    fi
    echo "  ${service}: healthy"
done

identity_url="http://localhost:${IDENTITY_PORT:-8180}"
echo "Checking identity discovery at ${identity_url}..."
curl -fsS "${identity_url}/realms/herdpulse/.well-known/openid-configuration" >/dev/null
echo "Local stack is healthy."
