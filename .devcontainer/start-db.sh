#!/usr/bin/env bash
set -uo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

# Reaproveita toda a logica (e a recuperacao automatica) do setup-db.sh.
bash "$ROOT_DIR/.devcontainer/setup-db.sh"
