package com.bank.domain;

public class CreditDecision {
    private final String customerId;
    private final boolean approved;
    private final Double approvedAmount;
    private final String rejectionReason;

    private CreditDecision(String customerId, boolean approved, Double approvedAmount, String rejectionReason) {
        this.customerId = customerId;
        this.approved = approved;
        this.approvedAmount = approvedAmount;
        this.rejectionReason = rejectionReason;
    }

    public static CreditDecision approved(String customerId, Double amount) {
        return new CreditDecision(customerId, true, amount, null);
    }

    public static CreditDecision rejected(String customerId, String reason) {
        return new CreditDecision(customerId, false, 0.0, reason);
    }

    public String getCustomerId() { return customerId; }
    public boolean isApproved() { return approved; }
    public Double getApprovedAmount() { return approvedAmount; }
    public String getRejectionReason() { return rejectionReason; }
}
