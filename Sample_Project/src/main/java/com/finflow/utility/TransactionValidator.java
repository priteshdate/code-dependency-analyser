package com.finflow.utility;

import com.finflow.model.Account;
import com.finflow.model.Payment;
import com.finflow.model.Transaction;
import java.math.BigDecimal;

public class TransactionValidator {
    public boolean isValid(Transaction transaction) {
        Account source = transaction.getSource();
        BigDecimal amount = transaction.getAmount();
        return amount.signum() > 0 && source.getBalance().compareTo(amount) >= 0;
    }

    public boolean isValid(Payment payment) {
        Transaction transaction = payment.getTransaction();
        return payment.getBeneficiary() != null && isValid(transaction);
    }
}
