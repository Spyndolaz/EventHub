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

# Garante a conexao mesmo se o container nao tiver pego o containerEnv do devcontainer.
export DB_URL="${DB_URL:-jdbc:postgresql://127.0.0.1:55432/eventhub}"
export DB_USERNAME="${DB_USERNAME:-postgres}"
export DB_PASSWORD="${DB_PASSWORD:-}"
export VITE_API_PROXY_TARGET="${VITE_API_PROXY_TARGET:-http://127.0.0.1:8080}"
# O proxy do Vite repassa o Origin do tunel do Codespaces; variavel de ambiente
# tem prioridade sobre o .env, garantindo que a liberacao valha mesmo com .env antigo.
export CORS_ALLOWED_ORIGIN_PATTERNS="${CORS_ALLOWED_ORIGIN_PATTERNS:-http://localhost:*,http://127.0.0.1:*,http://[::1]:*,https://*.app.github.dev,https://*.githubpreview.dev,https://*.preview.app.github.dev}"

ensure_database() {
  if command -v psql >/dev/null 2>&1 &&
    psql -h 127.0.0.1 -p 55432 -U postgres -d eventhub -tAc "SELECT 1" >/dev/null 2>&1; then
    return 0
  fi

  echo "Banco eventhub indisponivel. Preparando o PostgreSQL..."
  bash "$ROOT_DIR/.devcontainer/setup-db.sh"
}

ensure_database

backend_pid=""
frontend_pid=""

kill_tree() {
  local pid="$1"
  if [[ -z "$pid" ]]; then
    return
  fi
  if command -v pkill >/dev/null 2>&1; then
    pkill -TERM -P "$pid" 2>/dev/null || true
  fi
  kill "$pid" 2>/dev/null || true
}

cleanup() {
  kill_tree "$frontend_pid"
  kill_tree "$backend_pid"
  wait "$frontend_pid" 2>/dev/null || true
  wait "$backend_pid" 2>/dev/null || true
}

trap cleanup EXIT INT TERM

# Encerra instancias antigas. Sem isso, um backend/Vite da execucao anterior
# continua na porta, a nova instancia falha em silencio e o codigo antigo segue no ar.
free_port() {
  local port="$1"

  if command -v fuser >/dev/null 2>&1; then
    fuser -k "${port}/tcp" >/dev/null 2>&1 || true
  fi
  if command -v lsof >/dev/null 2>&1; then
    lsof -ti "tcp:${port}" 2>/dev/null | xargs -r kill 2>/dev/null || true
  fi
  if command -v ss >/dev/null 2>&1; then
    ss -ltnp "sport = :${port}" 2>/dev/null |
      grep -o 'pid=[0-9]*' |
      cut -d= -f2 |
      xargs -r kill 2>/dev/null || true
  fi
}

echo "Encerrando instancias antigas nas portas 8080 e 5173..."
free_port 8080
free_port 5173
pkill -f 'spring-boot:run' 2>/dev/null || true
pkill -f 'EventHubApplication' 2>/dev/null || true
sleep 1

# O backend demora (Maven + Spring). O frontend sobe em paralelo para a porta 5173
# responder imediatamente no Codespaces, sem "porta demorando para responder".
echo "Subindo o backend (perfil dev) em segundo plano..."
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev > >(tee "$BACKEND_LOG") 2>&1 &
backend_pid=$!

cd frontend
if [[ ! -d node_modules ]]; then
  echo "Instalando dependencias do frontend..."
  npm install
fi

echo "Subindo o frontend em http://localhost:5173 ..."
npm run dev -- --host 0.0.0.0 --port 5173 --strictPort &
frontend_pid=$!

echo ""
echo "Frontend: http://localhost:5173  (no Codespaces, abra a porta 5173)"
echo "API:      http://localhost:8080/api/v1"
echo "Swagger:  http://localhost:8080/swagger-ui.html"
echo ""

echo "Aguardando a API em http://127.0.0.1:8080 ..."
api_ready="false"
for _ in $(seq 1 180); do
  if ! kill -0 "$frontend_pid" 2>/dev/null; then
    echo "O frontend encerrou." >&2
    exit 1
  fi

  if ! kill -0 "$backend_pid" 2>/dev/null; then
    echo "O backend encerrou antes de responder." >&2
    echo "Ultimas linhas do log ($BACKEND_LOG):" >&2
    tail -n 40 "$BACKEND_LOG" 2>/dev/null || true
    break
  fi

  if curl -fsS http://127.0.0.1:8080/api/v1/health >/dev/null 2>&1; then
    api_ready="true"
    break
  fi

  sleep 1
done

if [[ "$api_ready" == "true" ]]; then
  echo "API pronta. Aplicacao disponivel."

  login_status="$(curl -s -o /dev/null -w '%{http_code}' \
    -X POST http://127.0.0.1:8080/api/v1/auth/login \
    -H 'Content-Type: application/json' \
    -H 'Origin: https://codespace-5173.app.github.dev' \
    -d '{"username":"admin","password":"admin123"}' 2>/dev/null || true)"
  echo "Teste de login (admin/admin123): HTTP ${login_status:-sem resposta}"

  if [[ "$login_status" != "200" ]]; then
    echo "Se o navegador mostrar 403, confira o log em $BACKEND_LOG." >&2
  fi
else
  echo "A API nao respondeu. Veja o log: $BACKEND_LOG" >&2
fi

wait "$frontend_pid"
