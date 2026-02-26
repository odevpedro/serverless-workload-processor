package com.bank.service;

import com.bank.domain.CreditAnalysisRequest;
import com.bank.domain.CreditDecision;
import org.springframework.stereotype.Component;

/**
 * Regra de negocio isolada — zero AWS, zero infraestrutura.
 * Testavel sem Lambda, sem DynamoDB, sem qualquer dependencia externa.
 */
@Component
public class CreditEvaluator {

    private static final int MIN_SCORE_FULL    = 700;
    private static final int MIN_SCORE_PARTIAL = 500;

    public CreditDecision evaluate(CreditAnalysisRequest request) {
        int score = request.getCreditScore();

        if (request.getAmount() <= 0 || request.getAmount() > 50000) {
            return CreditDecision.rejected(request.getCustomerId(),
                "Valor fora do limite permitido (R$100 a R$50.000)");
        }

        if (score >= MIN_SCORE_FULL) {
            return CreditDecision.approved(request.getCustomerId(), request.getAmount());
        }

        if (score >= MIN_SCORE_PARTIAL) {
            return CreditDecision.approved(request.getCustomerId(), request.getAmount() * 0.5);
        }

        return CreditDecision.rejected(request.getCustomerId(),
            "Score " + score + " abaixo do minimo de " + MIN_SCORE_PARTIAL);
    }
}
