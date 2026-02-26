package com.bank.domain;

public class CreditAnalysisRequest {
    private String customerId;
    private Double amount;
    private Integer creditScore;

    public CreditAnalysisRequest() {}

    public String getCustomerId() { return customerId; }
    public Double getAmount() { return amount; }
    public Integer getCreditScore() { return creditScore; }

    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public void setAmount(Double amount) { this.amount = amount; }
    public void setCreditScore(Integer creditScore) { this.creditScore = creditScore; }
}
