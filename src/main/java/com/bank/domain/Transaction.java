package com.bank.domain;

import java.time.LocalDate;

public class Transaction {
    private String customerId;
    private Double amount;
    private String type;
    private LocalDate date;

    public Transaction() {}
    public Transaction(String customerId, Double amount, String type, LocalDate date) {
        this.customerId = customerId;
        this.amount = amount;
        this.type = type;
        this.date = date;
    }

    public String getCustomerId() { return customerId; }
    public Double getAmount() { return amount; }
    public String getType() { return type; }
    public LocalDate getDate() { return date; }
}
