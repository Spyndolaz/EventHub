#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

if [[ "$(id -u)" -eq 0 ]]; then
  echo "Execute este script como usuario vscode, nao como root." >&2
  exit 1
fi

PG_BIN="$(find /usr/lib/postgresql -maxdepth 2 -type d -name bin 2>/dev/null | sort -V | tail -n1)"
if [[ -z "$PG_BIN" ]]; then
  echo "PostgreSQL nao encontrado na imagem. Rode 'Codespaces: Rebuild Container'." >&2
  exit 1
fi
export PATH="$PG_BIN:$PATH"

LOCAL_DIR="$ROOT_DIR/.local"
DATA_DIR="$LOCAL_DIR/pgdata"
RUN_DIR="$LOCAL_DIR/run"
LOG_FILE="$LOCAL_DIR/postgres.log"
PORT="${PGPORT:-55432}"

mkdir -p "$LOCAL_DIR" "$RUN_DIR"

init_db() {
  rm -rf "$DATA_DIR"
  initdb -D "$DATA_DIR" -U postgres --auth=trust --encoding=UTF8 --locale=C >/dev/null
}

start_db() {
  pg_ctl -D "$DATA_DIR" -o "-p $PORT -k $RUN_DIR" -l "$LOG_FILE" -w start
}

if [[ -f "$DATA_DIR/PG_VERSION" ]] && pg_ctl -D "$DATA_DIR" status >/dev/null 2>&1; then
  echo "PostgreSQL do projeto ja esta em execucao."
elif pg_isready -h 127.0.0.1 -p "$PORT" -q; then
  echo "PostgreSQL ja esta rodando em 127.0.0.1:$PORT."
else
  if [[ ! -f "$DATA_DIR/PG_VERSION" ]]; then
    init_db
  fi

  if ! start_db; then
    echo "Falha ao iniciar o PostgreSQL. Log ($LOG_FILE):" >&2
    tail -n 60 "$LOG_FILE" 2>/dev/null || true

    echo "Recriando o cluster local (.local/pgdata)..." >&2
    if [[ -e "$DATA_DIR" && ! -w "$DATA_DIR" ]]; then
      echo "Sem permissao para remover $DATA_DIR. Rode: sudo rm -rf .local/pgdata" >&2
      exit 1
    fi
    mv "$DATA_DIR" "$DATA_DIR.bak-$(date +%s)" 2>/dev/null || true
    init_db
    if ! start_db; then
      echo "O PostgreSQL continua falhando. Log ($LOG_FILE):" >&2
      tail -n 80 "$LOG_FILE" 2>/dev/null || true
      exit 1
    fi
  fi
fi

for _ in $(seq 1 30); do
  if pg_isready -h 127.0.0.1 -p "$PORT" -q; then
    break
  fi
  sleep 1
done

if ! psql -h 127.0.0.1 -p "$PORT" -U postgres -d postgres -tAc "SELECT 1 FROM pg_database WHERE datname = 'eventhub'" | grep -q 1; then
  createdb -h 127.0.0.1 -p "$PORT" -U postgres eventhub
fi

echo "PostgreSQL pronto em 127.0.0.1:$PORT (banco eventhub)."
