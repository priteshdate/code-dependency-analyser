package com.finflow.model;

public class Payment {
    private final Transaction transaction;
    private final Beneficiary beneficiary;
    private final String method;

    public Payment(Transaction transaction, Beneficiary beneficiary, String method) {
        this.transaction = transaction;
        this.beneficiary = beneficiary;
        this.method = method;
    }

    public Transaction getTransaction() { return transaction; }
    public Beneficiary getBeneficiary() { return beneficiary; }
    public String getMethod() { return method; }
}
