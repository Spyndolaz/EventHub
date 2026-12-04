#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

chmod +x mvnw scripts/*.sh

if ! command -v psql >/dev/null 2>&1; then
  sudo apt-get update
  sudo apt-get install -y --no-install-recommends postgresql postgresql-contrib
fi

sudo service postgresql start

for _ in $(seq 1 30); do
  if sudo -u postgres pg_isready -q; then
    break
  fi
  sleep 1
done

sudo -u postgres psql -v ON_ERROR_STOP=1 -c "ALTER USER postgres WITH PASSWORD 'postgres';"

if ! sudo -u postgres psql -tAc "SELECT 1 FROM pg_database WHERE datname = 'eventhub'" | grep -q 1; then
  sudo -u postgres createdb eventhub
fi

npm --prefix frontend install

echo "Codespace pronto. Execute: ./scripts/codespace.sh"
