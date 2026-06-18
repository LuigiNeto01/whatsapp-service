# whatsapp-service

API REST Spring Boot para enfileirar e enviar mensagens WhatsApp via Evolution API.

## Rodar

```powershell
New-Item -ItemType Directory -Force bucket
$env:DB_URL='jdbc:postgresql://localhost:5432/whatsapp_service'
$env:DB_USER='postgres'
$env:DB_PASSWORD='postgres'
$env:EVOLUTION_URL='http://localhost:8081'
$env:EVOLUTION_API_KEY='local-evolution-api-key-123'
$env:EVOLUTION_INSTANCE='default'
$env:JWT_SECRET='local-jwt-secret-min-32-chars-123'
docker compose up -d
.\mvnw.cmd spring-boot:run
```

Actuator: `GET /actuator/health`

Usuarios sao mantidos pelo banco. Para teste local, crie um usuario na tabela `whatservice.usuarios`.

## Login

```http
POST /api/auth/login
Content-Type: application/json

{"nome":"LuigiNeto","senha":"1324"}
```

## Envio

`POST /api/mensagens` com `multipart/form-data`:

- Header: `Authorization: Bearer <token>`
- `numero`: `+55DDDNUMERO`
- `mensagem`: texto
- `arquivo`: opcional

Retorna `202 Accepted`; o scheduler processa `PENDENTE` a cada 5 minutos, usa lock `FOR UPDATE SKIP LOCKED`, devolve `PROCESSANDO` antigo para `PENDENTE` apos 10 minutos e retenta `ERRO` antigo pelo `ERROR_RETRY_DELAY`.

Consultar status:

```http
GET /api/mensagens/{id}
Authorization: Bearer <token>
```

Listar por status:

```http
GET /api/mensagens?status=PENDENTE&page=0&size=20
Authorization: Bearer <token>
```

## Scripts

Texto simples:

```powershell
python .\script\send_text.py --numero "+5561999431956" --mensagem "teste"
```

Texto com anexo:

```powershell
python .\script\send_file.py --numero "+5561999431956" --mensagem "teste com anexo" --arquivo "C:\caminho\arquivo.pdf"
```

Script legado de teste rapido:

```powershell
python .\script\test_send.py --numero "+5561999431956" --mensagem "teste"
```

## Configuracao

Variaveis obrigatorias: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `EVOLUTION_URL`, `EVOLUTION_API_KEY`, `EVOLUTION_INSTANCE`, `JWT_SECRET`.

Variaveis opcionais: `BUCKET_DIR`, `JWT_EXPIRES`, `PROCESSOR_DELAY`, `PROCESSING_TIMEOUT`, `ERROR_RETRY_DELAY`, `RATE_LIMIT_ENABLED`, `RATE_LIMIT_SEND_PER_MINUTE`, `S3_BUCKET`, `S3_PREFIX`, `S3_REGION`, `S3_ENDPOINT`, `S3_ACCESS_KEY`, `S3_SECRET_KEY`.

Fonte Evolution Docker: documentacao oficial usa Docker Compose e imagem `evoapicloud/evolution-api` para v2.
