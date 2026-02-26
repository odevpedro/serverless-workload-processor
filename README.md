# serverless-lambda-triggers

> Repositório didático — 3 tipos de trigger do AWS Lambda em Java + Spring Cloud Function.
> Domínio: processador de crédito financeiro.

## Navegação entre branches

| Branch | Trigger | O que demonstra |
|--------|---------|-----------------|
| `main` | Visão Geral | Conceitos, diagramas e comparações |
| `http-trigger` | API Gateway → Lambda | Lambda acionada por HTTP REST |
| `s3-trigger` | S3 Upload → Lambda | Lambda acionada por upload de arquivo |
| `schedule-trigger` | EventBridge → Lambda | Lambda acionada por agendamento cron |

## Como rodar localmente

```bash
# Pré-requisitos: Java 17+, Docker, AWS SAM CLI
docker-compose up -d
git checkout http-trigger   # ou s3-trigger / schedule-trigger
sam build
sam local invoke CreditAnalysisFunction --event events/sample-event.json
```

## Estrutura comum

```
src/main/java/com/bank/
├── handler/    ← handler do trigger (muda por branch)
├── service/    ← lógica de negócio (igual em todas)
├── domain/     ← entidades (igual em todas)
└── config/     ← configuração Spring/Lambda
events/         ← payloads de exemplo para teste local
template.yaml   ← AWS SAM
docker-compose.yml  ← LocalStack
```
