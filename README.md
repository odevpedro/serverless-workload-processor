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


# Serverless — Diagramas Mermaid

Cole cada diagrama diretamente no Whimsical ou no README de cada branch.

---

## Diagrama 1 — Visão geral: Serverless vs Tradicional

```mermaid
graph LR
    subgraph Tradicional[" API Tradicional"]
        direction TB
        S["Servidor EC2/ECS\nRodando 24h\nPagando sempre"]
    end

    subgraph Serverless[" Serverless Lambda"]
        direction TB
        L["Função\nRoda sob demanda\nPaga por execução"]
    end

    Req1["Requisição"] --> S
    Req2["Requisição"] --> L

    style Tradicional fill:#fce4ec,stroke:#e91e63
    style Serverless fill:#e8f5e9,stroke:#4caf50
```

---

## Diagrama 2 — Os 3 triggers

```mermaid
graph TD
    subgraph Triggers["TRIGGERS"]
        T1[" HTTP Request\nvia API Gateway\nbranch: http-trigger"]
        T2[" S3 File Upload\narquivo enviado ao bucket\nbranch: s3-trigger"]
        T3[" Cron Schedule\nEventBridge Scheduler\nbranch: schedule-trigger"]
    end

    subgraph Lambda[" AWS LAMBDA"]
        F1["CreditAnalysisHandler"]
        F2["StatementProcessorHandler"]
        F3["CreditReviewHandler"]
    end

    subgraph Outputs["INTEGRAÇÕES DE SAÍDA"]
        O1["DynamoDB"]
        O2["SNS Topic"]
        O3["S3 Result Bucket"]
    end

    T1 -->|"POST /credits/analyze"| F1
    T2 -->|"ObjectCreated event"| F2
    T3 -->|"cron(0 2 * * ? *)"| F3

    F1 --> O1
    F2 --> O1
    F2 --> O3
    F3 --> O1
    F3 --> O2

    style T1 fill:#e3f2fd,stroke:#1976d2
    style T2 fill:#f3e5f5,stroke:#7b1fa2
    style T3 fill:#fff8e1,stroke:#f9a825
    style Lambda fill:#e8f5e9,stroke:#388e3c
```

---

## Diagrama 3 — Cold Start explicado

```mermaid
sequenceDiagram
    participant Client
    participant Lambda
    participant JVM

    Note over Lambda: Container destruído (idle)

    Client->>Lambda: Requisição chega
    Lambda->>JVM: Provisiona container (~200ms)
    JVM->>JVM: Carrega runtime JVM (~600ms)
    JVM->>JVM: Carrega Spring Context (~1200ms)
    JVM-->>Lambda: Pronto
    Lambda-->>Client: Resposta (~2000ms total) ← Cold Start

    Note over Lambda: Container aquecido (warm)

    Client->>Lambda: Próxima requisição
    Lambda-->>Client: Resposta (~50ms) ← Warm
```

---

## Diagrama 4 — HTTP Trigger fluxo completo

```mermaid
sequenceDiagram
    participant Client as Cliente
    participant APIGW as API Gateway
    participant Lambda as Lambda
    participant DynamoDB as DynamoDB

    Client->>APIGW: POST /credits/analyze
    Note over APIGW: Valida, roteia, transforma
    APIGW->>Lambda: APIGatewayProxyRequestEvent
    Note over Lambda: Desserializa body
    Lambda->>Lambda: CreditEvaluator.evaluate()
    Lambda->>DynamoDB: PutItem (resultado)
    DynamoDB-->>Lambda: OK
    Lambda-->>APIGW: APIGatewayProxyResponseEvent
    APIGW-->>Client: HTTP 200/422 + JSON
```

---

## Diagrama 5 — S3 Trigger fluxo completo

```mermaid
sequenceDiagram
    participant App as Sistema Bancário
    participant S3In as S3 Input Bucket
    participant Lambda as Lambda
    participant DynamoDB as DynamoDB
    participant S3Out as S3 Result Bucket

    App->>S3In: Upload extratos/jan-2024.csv
    Note over S3In: s3:ObjectCreated:Put event
    S3In->>Lambda: S3EventNotification
    Lambda->>S3In: GetObject (baixa CSV)
    S3In-->>Lambda: Conteúdo do arquivo
    Lambda->>Lambda: StatementParser.parse()
    Lambda->>DynamoDB: BatchWriteItem (transações)
    Lambda->>S3Out: PutObject resultado.json
    Note over App: Não espera resposta
    Note over Lambda: Fire-and-forget assíncrono
```

---

## Diagrama 6 — Schedule Trigger fluxo completo

```mermaid
sequenceDiagram
    participant EB as EventBridge
    participant Lambda as Lambda
    participant DynamoDB as DynamoDB
    participant SNS as SNS

    Note over EB: cron(0 2 * * ? *) — 02:00 UTC

    EB->>Lambda: ScheduledEvent
    Lambda->>DynamoDB: Scan — PENDING há mais de 48h
    DynamoDB-->>Lambda: Lista de créditos vencidos

    loop Para cada crédito vencido
        Lambda->>DynamoDB: UpdateItem status=EXPIRED
        Lambda->>SNS: Publish CreditExpiredEvent
    end

    Lambda-->>EB: "X créditos expirados"
    Note over SNS: Outros sistemas reagem
```

---

