#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

bash "$ROOT_DIR/.devcontainer/setup-db.sh"

npm --prefix frontend install

echo "Codespace pronto. Execute: ./scripts/codespace.sh"
