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

if command -v pg_isready >/dev/null 2>&1 && ! pg_isready -h localhost -q; then
  echo "PostgreSQL nao esta rodando. Rode: bash .devcontainer/setup.sh" >&2
  exit 1
fi

if [[ ! -x ./mvnw ]]; then
  chmod +x ./mvnw
fi

backend_pid=""

cleanup() {
  if [[ -n "$backend_pid" ]] && kill -0 "$backend_pid" 2>/dev/null; then
    kill "$backend_pid" 2>/dev/null || true
    wait "$backend_pid" 2>/dev/null || true
  fi
}

trap cleanup EXIT INT TERM

echo "Subindo o backend (perfil dev)..."
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev &
backend_pid=$!

echo "Aguardando a API em http://localhost:8080 ..."
api_ready="false"
for _ in $(seq 1 120); do
  if curl -fsS http://localhost:8080/api/v1/health >/dev/null 2>&1; then
    api_ready="true"
    break
  fi
  if ! kill -0 "$backend_pid" 2>/dev/null; then
    echo "O backend encerrou antes de responder. Veja o log acima." >&2
    exit 1
  fi
  sleep 1
done

if [[ "$api_ready" != "true" ]]; then
  echo "A API nao respondeu em 120s. Veja o log acima." >&2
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
