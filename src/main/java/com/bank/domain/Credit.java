package com.bank.domain;

import java.time.LocalDateTime;

public class Credit {
    private String id;
    private String customerId;
    private Double amount;
    private String status;
    private LocalDateTime createdAt;

    public Credit() {}

    public void expire() { this.status = "EXPIRED"; }

    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public Double getAmount() { return amount; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(String id) { this.id = id; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public void setAmount(Double amount) { this.amount = amount; }
    public void setStatus(String status) { this.status = status; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
