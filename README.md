# EventHub

Sistema de gestao de eventos com API REST em **Spring Boot 4** e frontend em **Vue 3 + TypeScript**. O projeto cobre cadastro de eventos, participantes, categorias, locais e inscricoes, com regras de negocio para capacidade, lotacao, cancelamento, reativacao e um dashboard com indicadores consolidados.

## Sumario

- [Stack](#stack)
- [Funcionalidades](#funcionalidades)
- [Regras de negocio](#regras-de-negocio)
- [Arquitetura](#arquitetura)
- [Como executar](#como-executar)
- [Variaveis de ambiente](#variaveis-de-ambiente)
- [API REST](#api-rest)
- [Seguranca](#seguranca)
- [Testes](#testes)
- [Frontend](#frontend)
- [Postman](#postman)
- [Estrutura do projeto](#estrutura-do-projeto)

## Stack

**Backend**

- Java 17 + Spring Boot 4.1
- Spring Web MVC, Spring Data JPA, Hibernate 7
- Spring Security + JWT (HMAC SHA-256)
- Bean Validation (Jakarta Validation)
- Flyway (migrations versionadas)
- PostgreSQL 18
- Springdoc OpenAPI / Swagger UI
- Spring Boot Actuator
- JUnit 6, Mockito, AssertJ, MockMvc, H2 (testes)

**Frontend**

- Vue 3 (Composition API) + TypeScript
- Vite
- Pinia
- Vue Router
- Axios

## Funcionalidades

- CRUD de categorias, locais e participantes
- CRUD de eventos com filtros por nome, categoria, local, status e data
- Controle automatico de vagas e lotacao
- Fechamento manual, fechamento por lotacao, cancelamento e reabertura de eventos
- Inscricoes com deteccao de duplicidade e reativacao de inscricao cancelada
- Dashboard com totais, eventos do dia, proximos eventos, evento mais popular, categoria mais utilizada, participantes por evento e inscricoes agrupadas por ano e mes
- Autenticacao JWT com perfis `ADMIN` e `ORGANIZADOR`
- Tratamento global de erros com respostas padronizadas
- Documentacao interativa via Swagger UI

## Regras de negocio

1. **Capacidade do local**: o limite de participantes de um evento nao pode ultrapassar a capacidade maxima do local.
2. **Conflito de agenda**: nao podem existir dois eventos no mesmo local, data e horario.
3. **Limite vs. inscricoes**: o limite de um evento nao pode ser reduzido abaixo da quantidade de inscricoes ativas.
4. **Evento aberto**: apenas eventos `ABERTO` aceitam novas inscricoes.
5. **Lotacao**: ao preencher a ultima vaga, o evento e fechado automaticamente com `motivoFechamento = LOTACAO`.
6. **Reabertura automatica**: ao cancelar uma inscricao, o evento so reabre automaticamente se estava fechado por `LOTACAO`. Eventos fechados manualmente (`MANUAL`) ou cancelados nunca reabrem sozinhos.
7. **Duplicidade**: um participante so pode ter uma inscricao por evento. Se a inscricao existente estiver `CANCELADA`, o mesmo registro e reativado (nao e criado outro).
8. **Evento cancelado**: nao aceita inscricoes, nao pode ser editado, reaberto ou reativado.
9. **Exclusoes protegidas**: nao e possivel excluir evento com inscricoes, participante com inscricoes, local com eventos ou categoria com eventos.
10. **Dashboard**: totais gerais e inscricoes ativas/canceladas sao contabilizados separadamente. Popularidade e vagas consideram somente inscricoes `ATIVA`. As inscricoes por mes sao agrupadas por `ano + mes`.

## Arquitetura

```
src/main/java/com/example/eventhub
├── config        # Security, CORS, OpenAPI
├── controller    # Endpoints REST /api/v1
├── dto           # Requests, responses e resumos
├── exception     # Excecoes de negocio e handler global
├── mapper        # Conversao entidade <-> DTO
├── model         # Entidades JPA
├── repository    # Spring Data JPA
├── security      # JWT (geracao, filtro, erros)
├── service       # Regras de negocio
└── status        # Enums de status
```

- Controllers nao acessam repositorios diretamente.
- Services concentram as regras e transacoes.
- DTOs evitam expor entidades JPA e possuem validacao declarativa.
- `GlobalExceptionHandler` converte excecoes em `ApiErrorResponse` com `400`, `404`, `409` ou `500`.
- As migrations Flyway criam o schema (`V1`), indices (`V2`) e dados de demonstracao (`V3`, perfil `dev`).

## Como executar

### Pre-requisitos

- Java 17+
- PostgreSQL 13+ (testado com 18)
- Node.js 20+ e npm (para o frontend)

### 1. Inicio rapido (Windows)

```powershell
.\scripts\dev.ps1
```

O script:

- inicia um **PostgreSQL proprio do projeto** em `.local/pgdata`, na porta `55432`, com usuario `postgres` e sem senha;
- cria o banco `eventhub` se ele nao existir;
- cria os arquivos `.env` e `frontend/.env` a partir dos exemplos, se ainda nao existirem;
- abre o backend e o frontend em janelas separadas;
- aguarda o backend responder antes de abrir o navegador.

URLs:

- Frontend: `http://localhost:5173`
- API: `http://localhost:8080/api/v1`
- Health: `http://localhost:8080/api/v1/health`
- Swagger: `http://localhost:8080/swagger-ui.html`

Para encerrar tudo:

```powershell
.\scripts\stop-dev.ps1
```

### 2. Banco de dados

O fluxo padrao nao usa o PostgreSQL do sistema e nao precisa de senha. O cluster fica em
`.local/pgdata` (ignorado pelo Git) na porta `55432`.

```powershell
.\scripts\dev-db.ps1 start    # inicia e garante o banco eventhub
.\scripts\dev-db.ps1 status   # mostra o estado
.\scripts\dev-db.ps1 stop     # para o cluster do projeto
.\scripts\dev-db.ps1 reset    # apaga e recria o cluster do zero
```

As tabelas e os dados de demonstracao sao criados pelo Flyway na primeira subida do backend
com o perfil `dev`.

Se preferir usar o PostgreSQL do sistema (normalmente na `5432`), ajuste o `.env`:

```env
DB_URL=jdbc:postgresql://localhost:5432/eventhub
DB_USERNAME=postgres
DB_PASSWORD=sua-senha
```

### 3. Backend

```powershell
.\scripts\backend.ps1
```

O script cria o `.env` se necessario e executa:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

O Spring le o `.env` da raiz automaticamente (`spring.config.import`). Variaveis de ambiente
reais continuam tendo prioridade sobre o arquivo. O backend sobe em `http://localhost:8080`.

O endpoint `GET /api/v1/health` e o `/actuator/health` permitem verificar se a API esta no ar.

### 4. Frontend

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

O Vite sobe em `http://localhost:5173` (e também aceita conexões pelo IP da máquina) e
encaminha `/api` para `http://localhost:8080`.

Se a API estiver fora do ar, o frontend mostra um aviso fixo **Servidor indisponível** com o
botão **Tentar novamente**, que consulta `GET /api/v1/health` antes de recarregar a página.

O `frontend/.env` controla portas, host, base path e destino do backend:

```env
VITE_API_BASE_URL=/api/v1
VITE_API_PROXY_TARGET=http://localhost:8080
VITE_PORT=5173
VITE_PREVIEW_PORT=4173
VITE_HOST=0.0.0.0
VITE_BASE_PATH=/
```

Cenários comuns:

| Cenário | Ajuste |
| --- | --- |
| Backend em outra máquina/porta | `VITE_API_PROXY_TARGET=http://192.168.0.10:8080` |
| Frontend em outra porta | `VITE_PORT=5174` (o proxy acompanha automaticamente) |
| Acesso pela rede/plataforma | `VITE_HOST=0.0.0.0` e libere a porta no firewall |
| Deploy em subpasta | `VITE_BASE_PATH=/eventhub/` |
| API sem proxy | `VITE_API_BASE_URL=http://192.168.0.10:8080/api/v1` |

Para testar o build de produção localmente, `npm run preview` usa a porta `4173` e o mesmo
proxy configurado para `/api`.

Para build de producao:

```bash
npm run build
```

Os arquivos finais ficam em `frontend/dist`.

### 5. GitHub Codespaces

O repositorio inclui um devcontainer com Java 17, Node 20 e PostgreSQL instalado no proprio
container. Nao e preciso instalar nada nem configurar `.env`:

1. No GitHub, abra o repositorio e clique em **Code > Codespaces > Create codespace**.
   Atalho: <https://codespaces.new/otavio-espindola/EventHub>.
2. Aguarde a criacao do container. O `.devcontainer/setup.sh` instala o PostgreSQL, cria o
   banco `eventhub` e roda o `npm install` do frontend.
3. No terminal do Codespace, execute:

   ```bash
   ./scripts/codespace.sh
   ```

4. Abra a porta **5173** na aba **Ports** (ela abre automaticamente). A API fica na **8080**
   e o Swagger na **8080/swagger-ui.html**.

O script sobe o backend com o perfil `dev` em segundo plano e inicia o Vite em paralelo, para a
porta **5173** responder de imediato (o Maven/Spring pode levar alguns minutos na primeira vez).
Quando a API responde em `/api/v1/health`, a aplicacao fica pronta. O PostgreSQL roda dentro do
container em `127.0.0.1:55432` (usuario `postgres`, sem senha), com os dados em `.local/pgdata`,
e e iniciado automaticamente ao abrir o Codespace.

O CORS da API ja libera os dominios de port forwarding do Codespaces
(`https://*.app.github.dev`), necessarios porque o proxy do Vite repassa o cabecalho `Origin`
do navegador para o backend.

Se a porta **5173** mostrar "demorando para responder" ou **502**, aguarde alguns segundos e
recarregue: o Vite ja esta de pe e o aviso normalmente e o navegador tentando antes do tunel do
Codespaces ficar pronto. Confirmar no terminal que aparece `Local: http://localhost:5173/`.

O script encerra automaticamente instancias antigas do backend e do Vite nas portas **8080** e
**5173** antes de subir as novas, e ao final testa o login (`admin/admin123`) imprimindo o
status HTTP. Se aparecer `HTTP 403` no teste, o backend em execucao ainda e o antigo: pare com
`Ctrl+C` e rode `./scripts/codespace.sh` de novo.

Credenciais de demonstracao: `admin/admin123` e `organizador/org123`.

> No Codespaces/Linux o terminal e `bash`: use `./scripts/codespace.sh`. Os scripts `.ps1`
> sao para Windows PowerShell.

Se aparecer **"Java 17+ nao encontrado"** no Codespace, ele foi criado antes do devcontainer
entrar no repositorio. Rode `git pull`, abra a Command Palette (`Ctrl+Shift+P`) e execute
**Codespaces: Rebuild Container**. Depois rode `./scripts/codespace.sh` de novo.

Se o container continuar falhando, abra **Codespaces: View Creation Log** e verifique a
primeira mensagem de erro do build.

Se o terminal pedir a senha do usuario `vscode` para `sudo`, o container ainda esta com a
configuracao antiga. Rode `git pull` e depois **Codespaces: Rebuild Container**. A configuracao
atual instala o PostgreSQL na imagem e nao usa `sudo` em tempo de execucao.

Se o backend encerrar antes de responder, o script mostra as ultimas linhas do erro e grava
o log completo em `.local/backend.log`. Para preparar o PostgreSQL e o banco manualmente:

```bash
bash .devcontainer/setup.sh
./scripts/codespace.sh
```

Se o PostgreSQL nao iniciar, veja o log `.local/postgres.log`. Para recriar o cluster local
do zero (os dados de demonstracao sao recriados pelo Flyway):

```bash
rm -rf .local/pgdata
./scripts/codespace.sh
```

### 6. Build completo do backend

```bash
./mvnw clean verify
```

## Variaveis de ambiente

| Variavel | Padrao | Descricao |
| --- | --- | --- |
| `SERVER_PORT` | `8080` | Porta do backend |
| `DB_URL` | `jdbc:postgresql://127.0.0.1:55432/eventhub` | URL JDBC do cluster local do projeto |
| `DB_USERNAME` | `postgres` | Usuario do banco |
| `DB_PASSWORD` | vazio | Senha do banco |
| `JWT_SECRET` | segredo de desenvolvimento | Chave HMAC (minimo 32 caracteres) |
| `JWT_EXPIRATION_MINUTES` | `120` | Validade do token |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,...` | Origens exatas permitidas (produção) |
| `CORS_ALLOWED_ORIGIN_PATTERNS` | `http://localhost:*,...` | Padrões de origem para desenvolvimento (qualquer porta local) |
| `APP_ADMIN_USERNAME` | `admin` | Usuario administrador |
| `APP_ADMIN_PASSWORD` | `admin123` | Senha do administrador |
| `APP_ORGANIZADOR_USERNAME` | `organizador` | Usuario organizador |
| `APP_ORGANIZADOR_PASSWORD` | `org123` | Senha do organizador |

> **Producao**: troque `JWT_SECRET` e as credenciais de demonstracao. Nunca versione o `.env`.

Variaveis do frontend (`frontend/.env`):

| Variavel | Padrao | Descricao |
| --- | --- | --- |
| `VITE_API_BASE_URL` | `/api/v1` | Caminho da API usado pelo navegador |
| `VITE_API_PROXY_TARGET` | `http://localhost:8080` | Destino do proxy do Vite (dev e preview) |
| `VITE_PORT` | `5173` | Porta do servidor de desenvolvimento |
| `VITE_PREVIEW_PORT` | `4173` | Porta do `npm run preview` |
| `VITE_HOST` | `0.0.0.0` | Interface de escuta (rede/plataforma) |
| `VITE_BASE_PATH` | `/` | Subpasta pública do app |

## API REST

Base: `http://localhost:8080/api/v1`

### Autenticacao

| Metodo | Rota | Descricao |
| --- | --- | --- |
| POST | `/auth/login` | Autentica e retorna o JWT |
| GET | `/auth/me` | Retorna usuario e perfis autenticados |

Exemplo de login:

```json
{ "username": "admin", "password": "admin123" }
```

### Dashboard

| Metodo | Rota | Descricao |
| --- | --- | --- |
| GET | `/dashboard` | Indicadores consolidados |

### Categorias

| Metodo | Rota | Descricao |
| --- | --- | --- |
| GET | `/categorias` | Lista categorias |
| GET | `/categorias/{id}` | Busca por ID |
| POST | `/categorias` | Cria categoria |
| PUT | `/categorias/{id}` | Atualiza categoria |
| DELETE | `/categorias/{id}` | Exclui categoria sem eventos |

### Locais

| Metodo | Rota | Descricao |
| --- | --- | --- |
| GET | `/locais` | Lista locais |
| GET | `/locais/{id}` | Busca por ID |
| POST | `/locais` | Cria local |
| PUT | `/locais/{id}` | Atualiza local |
| DELETE | `/locais/{id}` | Exclui local sem eventos |

### Participantes

| Metodo | Rota | Descricao |
| --- | --- | --- |
| GET | `/participantes` | Lista participantes |
| GET | `/participantes/{id}` | Busca por ID |
| POST | `/participantes` | Cria participante |
| PUT | `/participantes/{id}` | Atualiza participante |
| DELETE | `/participantes/{id}` | Exclui participante sem inscricoes |

### Eventos

| Metodo | Rota | Descricao |
| --- | --- | --- |
| GET | `/eventos` | Lista com filtros `nome`, `categoriaId`, `localId`, `status`, `data` |
| GET | `/eventos/{id}` | Busca por ID |
| POST | `/eventos` | Cria evento |
| PUT | `/eventos/{id}` | Atualiza evento |
| DELETE | `/eventos/{id}` | Exclui evento sem inscricoes |
| PATCH | `/eventos/{id}/fechar` | Fecha manualmente |
| PATCH | `/eventos/{id}/reabrir` | Reabre evento fechado |
| PATCH | `/eventos/{id}/cancelar` | Cancela evento |

### Inscricoes

| Metodo | Rota | Descricao |
| --- | --- | --- |
| GET | `/inscricoes` | Lista inscricoes |
| GET | `/inscricoes/{id}` | Busca por ID |
| POST | `/inscricoes` | Cria (ou reativa) inscricao |
| PATCH | `/inscricoes/{id}/cancelar` | Cancela inscricao |

### Formato de erro

```json
{
  "timestamp": "2026-12-03T20:00:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "Evento sem vagas disponiveis",
  "path": "/api/v1/inscricoes",
  "fieldErrors": null
}
```

## Seguranca

- Todos os endpoints (exceto login, Swagger e health/info) exigem `Authorization: Bearer <token>`.
- `ADMIN`: acesso total, incluindo exclusoes e CRUD de categorias, locais e participantes.
- `ORGANIZADOR`: gerencia eventos e inscricoes; nao exclui registros nem altera cadastros base.
- Senhas armazenadas com BCrypt (usuarios in-memory configuraveis por variavel de ambiente).
- Sessao stateless e protecao CSRF desabilitada por se tratar de API com token.
- CORS restrito as origens configuradas.

## Testes

```bash
./mvnw test
```

A suite cobre:

- Regras dos services: evento, inscricao, categoria, local, participante e dashboard
- Validacao dos DTOs (campos obrigatorios, formatos e limites)
- Controllers com MockMvc (201 + Location, 400, 404, 409, 204)
- Integracao de repositorios com H2 (unicidade de CPF/e-mail, conflito de horario, unicidade de inscricao, integridade referencial e agrupamento por mes)
- Contexto completo da aplicacao com perfil `test`

Os testes usam H2 em memoria e nao dependem de um PostgreSQL local ou Docker.

## Frontend

Telas implementadas:

- Login com contas de demonstracao
- Dashboard com cards, graficos de barras e listas
- Eventos: filtros, criacao, edicao, fechar, reabrir, cancelar e excluir (admin)
- Inscricoes: criacao com reativacao automatica e cancelamento
- Participantes: busca, CRUD e mascaras de CPF/telefone
- Categorias e Locais: CRUD

O token e persistido em `localStorage`; um interceptor Axios injeta o `Bearer` e redireciona para o login em respostas `401`. As rotas protegidas usam guard do Vue Router.

## Postman

Importe a colecao em `docs/EventHub.postman_collection.json`. Ela usa as variaveis:

- `baseUrl` (padrao `http://localhost:8080/api/v1`)
- `token` (preenchido automaticamente pelo request de login)

## Estrutura do projeto

```
EventHub/
├── docs/                       # Colecao Postman
├── frontend/                   # Vue 3 + Vite
│   ├── src/api                 # Cliente Axios e endpoints
│   ├── src/components          # Componentes reutilizaveis
│   ├── src/router              # Rotas e guards
│   ├── src/stores              # Pinia (auth e toasts)
│   ├── src/views               # Telas
│   └── src/types               # Tipos TypeScript
├── src/main/java               # Backend Spring Boot
├── src/main/resources
│   ├── db/migration            # Flyway V1 e V2
│   ├── db/seed                 # Dados de demonstracao (perfil dev)
│   └── application*.properties
├── src/test                    # Testes automatizados
├── .env.example
├── pom.xml
└── README.md
```
