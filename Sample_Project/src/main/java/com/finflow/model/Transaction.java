package com.finflow.model;

import java.math.BigDecimal;

public class Transaction {
    private final String id;
    private final Account source;
    private final BigDecimal amount;
    private String status = "PENDING";

    public Transaction(String id, Account source, BigDecimal amount) {
        this.id = id;
        this.source = source;
        this.amount = amount;
    }

    public String getId() { return id; }
    public Account getSource() { return source; }
    public BigDecimal getAmount() { return amount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
