#!/usr/bin/env bash
# Start the Spring API with local settings from spring-backend/.env
# (defaults to the Neon cloud database; falls back to local PG if unset).
#
#   ./run-local.sh
#
set -euo pipefail
cd "$(dirname "$0")"

if [ -f ./.env ]; then
  set -a
  # shellcheck disable=SC1091
  source ./.env
  set +a
else
  echo "warning: spring-backend/.env not found — using application.yml defaults" >&2
fi

exec ./mvnw -q spring-boot:run
