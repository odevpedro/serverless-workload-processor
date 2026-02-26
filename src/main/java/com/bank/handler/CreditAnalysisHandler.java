package com.bank.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import com.bank.domain.CreditAnalysisRequest;
import com.bank.domain.CreditDecision;
import com.bank.service.CreditEvaluator;
import com.bank.service.DynamoDbPersister;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;

/**
 * Lambda acionada por requisição HTTP via API Gateway.
 *
 * Recebe: APIGatewayProxyRequestEvent (HTTP body como String)
 * Devolve: APIGatewayProxyResponseEvent (HTTP status + body)
 *
 * Objetos inicializados FORA do handleRequest para reutilizacao entre invocacoes
 * — reduz latencia apos o primeiro Cold Start.
 */
public class CreditAnalysisHandler
    implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private final ObjectMapper mapper    = new ObjectMapper();
    private final CreditEvaluator evaluator = new CreditEvaluator();
    private final DynamoDbPersister persister = new DynamoDbPersister();

    @Override
    public APIGatewayProxyResponseEvent handleRequest(
        APIGatewayProxyRequestEvent input, Context context
    ) {
        context.getLogger().log("RequestId: " + context.getAwsRequestId());

        try {
            CreditAnalysisRequest request = mapper.readValue(
                input.getBody(), CreditAnalysisRequest.class);

            CreditDecision decision = evaluator.evaluate(request);
            persister.save(decision);

            int statusCode = decision.isApproved() ? 200 : 422;
            return response(statusCode, mapper.writeValueAsString(decision));

        } catch (IllegalArgumentException e) {
            return response(400, "{\"error\":\"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            context.getLogger().log("Erro: " + e.getMessage());
            return response(500, "{\"error\":\"Erro interno\"}");
        }
    }

    private APIGatewayProxyResponseEvent response(int statusCode, String body) {
        return new APIGatewayProxyResponseEvent()
            .withStatusCode(statusCode)
            .withHeaders(Map.of("Content-Type", "application/json"))
            .withBody(body);
    }
}
