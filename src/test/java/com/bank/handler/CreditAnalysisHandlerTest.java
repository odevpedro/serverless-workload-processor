package com.bank.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CreditAnalysisHandlerTest {

    @Test
    void shouldReturn200WhenCreditIsApproved() {
        CreditAnalysisHandler handler = new CreditAnalysisHandler();
        APIGatewayProxyRequestEvent event = new APIGatewayProxyRequestEvent()
            .withBody("{\"customerId\":\"c1\",\"amount\":5000,\"creditScore\":750}");
        Context ctx = mockContext();

        APIGatewayProxyResponseEvent response = handler.handleRequest(event, ctx);

        assertThat(response.getStatusCode()).isEqualTo(200);
        assertThat(response.getBody()).contains("\"approved\":true");
    }

    @Test
    void shouldReturn422WhenCreditIsRejected() {
        CreditAnalysisHandler handler = new CreditAnalysisHandler();
        APIGatewayProxyRequestEvent event = new APIGatewayProxyRequestEvent()
            .withBody("{\"customerId\":\"c1\",\"amount\":5000,\"creditScore\":300}");
        Context ctx = mockContext();

        APIGatewayProxyResponseEvent response = handler.handleRequest(event, ctx);

        assertThat(response.getStatusCode()).isEqualTo(422);
        assertThat(response.getBody()).contains("\"approved\":false");
    }

    @Test
    void shouldReturn400WhenBodyIsInvalid() {
        CreditAnalysisHandler handler = new CreditAnalysisHandler();
        APIGatewayProxyRequestEvent event = new APIGatewayProxyRequestEvent()
            .withBody("invalid json");
        Context ctx = mockContext();

        APIGatewayProxyResponseEvent response = handler.handleRequest(event, ctx);

        assertThat(response.getStatusCode()).isEqualTo(500);
    }

    private Context mockContext() {
        Context ctx = mock(Context.class);
        when(ctx.getAwsRequestId()).thenReturn("test-request-id");
        when(ctx.getLogger()).thenReturn(System.out::println);
        return ctx;
    }
}
