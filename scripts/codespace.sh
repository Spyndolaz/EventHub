#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

if ! command -v java >/dev/null 2>&1; then
  echo "Java 17+ nao encontrado." >&2
  echo "No Codespaces, rode 'Codespaces: Rebuild Container' para aplicar o devcontainer." >&2
  echo "No Windows, use .\\scripts\\dev.ps1 com o JDK 17 instalado." >&2
  exit 1
fi

if ! command -v npm >/dev/null 2>&1; then
  echo "Node.js/npm nao encontrado. Use o devcontainer do projeto ou instale o Node 20+." >&2
  exit 1
fi

if [[ ! -x ./mvnw ]]; then
  chmod +x ./mvnw
fi

LOG_DIR="$ROOT_DIR/.local"
BACKEND_LOG="$LOG_DIR/backend.log"
mkdir -p "$LOG_DIR"

ensure_database() {
  if command -v psql >/dev/null 2>&1 &&
    PGPASSWORD=postgres psql -h localhost -U postgres -d eventhub -tAc "SELECT 1" >/dev/null 2>&1; then
    return 0
  fi

  echo "Banco eventhub indisponivel. Preparando o PostgreSQL..."
  bash "$ROOT_DIR/.devcontainer/setup-db.sh"
}

ensure_database

backend_pid=""

kill_backend() {
  if [[ -z "$backend_pid" ]]; then
    return
  fi
  if command -v pkill >/dev/null 2>&1; then
    pkill -TERM -P "$backend_pid" 2>/dev/null || true
  fi
  kill "$backend_pid" 2>/dev/null || true
  wait "$backend_pid" 2>/dev/null || true
}

cleanup() {
  kill_backend
}

trap cleanup EXIT INT TERM

echo "Subindo o backend (perfil dev)..."
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev > >(tee "$BACKEND_LOG") 2>&1 &
backend_pid=$!

echo "Aguardando a API em http://localhost:8080 ..."
api_ready="false"
for _ in $(seq 1 120); do
  if curl -fsS http://localhost:8080/api/v1/health >/dev/null 2>&1; then
    api_ready="true"
    break
  fi
  if ! kill -0 "$backend_pid" 2>/dev/null; then
    echo "O backend encerrou antes de responder." >&2
    echo "Ultimas linhas do log ($BACKEND_LOG):" >&2
    tail -n 40 "$BACKEND_LOG" 2>/dev/null || true
    exit 1
  fi
  sleep 1
done

if [[ "$api_ready" != "true" ]]; then
  echo "A API nao respondeu em 120s." >&2
  echo "Ultimas linhas do log ($BACKEND_LOG):" >&2
  tail -n 40 "$BACKEND_LOG" 2>/dev/null || true
  exit 1
fi

echo "API pronta."
echo "Frontend: http://localhost:5173"
echo "API:      http://localhost:8080/api/v1"
echo "Swagger:  http://localhost:8080/swagger-ui.html"

cd frontend
if [[ ! -d node_modules ]]; then
  npm install
fi

npm run dev
