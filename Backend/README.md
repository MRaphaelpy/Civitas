# Civitas API

Plataforma de participação cidadã para registro de ocorrências urbanas com API REST, integração WhatsApp e integração Telegram.

## Visão geral

- Stack: Java 17, Spring Boot, PostgreSQL, Docker Compose
- Porta da aplicação no código: 8081
- Banco padrão: civitas_db

## Pré-requisitos

### Rodando com Docker

- Docker
- Docker Compose

### Rodando local

- Java 17
- PostgreSQL 14+
- Maven Wrapper (já incluso no projeto)

## 1) Configurar variáveis de ambiente

Use o arquivo [.env](.env) para desenvolvimento local e Docker Compose.

### Variáveis de banco

- DB_HOST
- DB_PORT
- DB_NAME
- DB_USER
- DB_PASSWORD

### Variáveis do WhatsApp (Meta Cloud API)

- WHATSAPP_TOKEN: token de acesso da Meta
- WHATSAPP_PHONE_ID: Phone Number ID da conta WhatsApp Cloud API
- WHATSAPP_VERIFY_TOKEN: token usado na verificação do webhook GET
- WHATSAPP_ENABLED: true para chamadas reais, false para modo mock

### Variáveis do Telegram

- TELEGRAM_BOT_TOKEN: token do bot criado no BotFather
- TELEGRAM_API_URL: normalmente https://api.telegram.org
- TELEGRAM_WEBHOOK_SECRET: segredo usado na URL do webhook
- TELEGRAM_ENABLED: true para chamadas reais, false para modo mock

### Variáveis de upload

- UPLOAD_DIR
- UPLOAD_BASE_URL

## 2) Como rodar o projeto

### Opção A: Docker Compose

1. Ajuste o arquivo [.env](.env).
2. Suba os serviços:

```bash
docker-compose up --build
```

3. Acesse:

- API: http://localhost:8081
- Swagger: http://localhost:8081/swagger-ui.html
- Health: http://localhost:8081/actuator/health

### Opção B: Local (sem Docker)

1. Suba o PostgreSQL local.
2. Garanta que o [.env](.env) esteja preenchido (ou exporte as variáveis no terminal).
3. Rode a aplicação:

```bash
./mvnw spring-boot:run
```

4. Acesse:

- API: http://localhost:8081
- Swagger: http://localhost:8081/swagger-ui.html

## 3) Configurar webhook do WhatsApp

Endpoint da API:

- GET /webhook/whatsapp (verificação Meta)
- POST /webhook/whatsapp (eventos)

Passos:

1. Exponha sua API com ngrok na porta 8081.
2. No painel Meta Developers, configure:
   - Callback URL: https://SEU-NGROK.ngrok-free.app/webhook/whatsapp
   - Verify Token: o mesmo valor de WHATSAPP_VERIFY_TOKEN
3. Assine o campo messages no webhook.

## 4) Configurar webhook do Telegram

Endpoint da API:

- POST /webhook/telegram/{secret}

O secret deve ser o valor de TELEGRAM_WEBHOOK_SECRET.

1. Exponha sua API com ngrok na porta 8081.
2. Registre o webhook no Telegram:

```bash
curl -X POST "https://api.telegram.org/botSEU_TOKEN/setWebhook" \
  -H "Content-Type: application/json" \
  -d '{"url":"https://SEU-NGROK.ngrok-free.app/webhook/telegram/SEU_SEGREDO"}'
```

3. Verifique status:

```bash
curl "https://api.telegram.org/botSEU_TOKEN/getWebhookInfo"
```

## 5) Endpoints principais da API

- POST /api/v1/ocorrencias
- GET /api/v1/ocorrencias
- GET /api/v1/ocorrencias/{id}
- PATCH /api/v1/ocorrencias/{id}/status
- GET /api/v1/ocorrencias/geo/raio
- GET /api/v1/ocorrencias/geo/bbox
- GET /api/v1/ocorrencias/estatisticas

## 6) Dicas de segurança

- Não versionar .env
- Não manter tokens em application.yml
- Rotacionar tokens se forem expostos
- Usar segredo forte no webhook do Telegram

## 7) Solução de problemas

- Webhook não recebe eventos:
  - confira se o ngrok está ativo
  - confira se a URL pública está correta
  - valide o secret do Telegram e o verify token do WhatsApp
- API sobe mas integração não envia resposta:
  - confira se WHATSAPP_ENABLED/TELEGRAM_ENABLED está true
  - confira se tokens foram preenchidos corretamente
