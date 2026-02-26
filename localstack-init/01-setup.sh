#!/bin/bash
echo "Criando recursos AWS locais..."

aws --endpoint-url=http://localhost:4566 s3 mb s3://financial-statements
aws --endpoint-url=http://localhost:4566 s3 mb s3://financial-results

aws --endpoint-url=http://localhost:4566 dynamodb create-table \
  --table-name credit-analysis \
  --attribute-definitions AttributeName=id,AttributeType=S \
  --key-schema AttributeName=id,KeyType=HASH \
  --billing-mode PAY_PER_REQUEST

aws --endpoint-url=http://localhost:4566 sns create-topic \
  --name credit-expired-events

echo "Recursos criados com sucesso."
