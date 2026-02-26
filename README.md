# serverless-lambda-triggers — branch `http-trigger`

> Lambda acionada por requisição HTTP via API Gateway.

## Como funciona

```
Cliente → POST /credits/analyze
       → API Gateway (valida, roteia)
       → Lambda (avalia crédito)
       → DynamoDB (persiste resultado)
       → HTTP 200/422 de volta ao cliente
```

## Rodar localmente

```bash
docker-compose up -d
sam build
sam local invoke CreditAnalysisFunction --event events/sample-event.json
sam local start-api  # sobe em http://localhost:3000
```

## Cold Start

O http-trigger é onde o Cold Start mais impacta — o cliente está esperando.
Mitigação aplicada: dependências inicializadas fora do handleRequest.
