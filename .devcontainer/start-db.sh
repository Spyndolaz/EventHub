#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DATA_DIR="$ROOT_DIR/.local/pgdata"
LOG_FILE="$ROOT_DIR/.local/postgres.log"
PORT="${PGPORT:-55432}"

if [[ ! -f "$DATA_DIR/PG_VERSION" ]]; then
  exit 0
fi

PG_BIN="$(find /usr/lib/postgresql -maxdepth 2 -type d -name bin 2>/dev/null | sort -V | tail -n1)"
if [[ -z "$PG_BIN" ]]; then
  exit 0
fi
export PATH="$PG_BIN:$PATH"

if ! pg_ctl -D "$DATA_DIR" status >/dev/null 2>&1; then
  pg_ctl -D "$DATA_DIR" -o "-p $PORT" -l "$LOG_FILE" start >/dev/null
fi
