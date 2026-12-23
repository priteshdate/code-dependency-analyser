package com.finflow.model;

import java.math.BigDecimal;

public class Account {
    private final String number;
    private final User owner;
    private BigDecimal balance = BigDecimal.ZERO;

    public Account(String number, User owner) {
        this.number = number;
        this.owner = owner;
    }

    public String getNumber() { return number; }
    public User getOwner() { return owner; }
    public BigDecimal getBalance() { return balance; }
    public void credit(BigDecimal amount) { balance = balance.add(amount); }
    public void debit(BigDecimal amount) { balance = balance.subtract(amount); }
}
