# ADR 001 - Serverless com AWS Lambda por tipo de trigger

**Status:** Aceito

## Contexto
Sistema de credito com tres operacoes de naturezas distintas:
- Analise de credito em tempo real (usuario aguardando)
- Processamento de extratos bancarios (assíncrono, arquivo grande)
- Revisao diaria de creditos vencidos (job noturno)

## Decisao
Serverless com AWS Lambda, organizado por tipo de trigger.

## Justificativa
- Analise de credito: HTTP trigger com API Gateway — resposta imediata
- Processamento de extratos: S3 trigger — sem servidor esperando upload
- Revisao diaria: Schedule trigger — zero custo quando nao executa

## Quando revisitar
- Latencia de Cold Start se tornar inaceitavel para o HTTP trigger
- Volume de extratos exigir mais de 15 minutos de processamento (limite Lambda)
- Custo de Provisioned Concurrency for maior que manter um servidor dedicado
