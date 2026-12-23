package com.finflow.service;

import com.finflow.model.Account;
import com.finflow.model.Beneficiary;
import com.finflow.model.Payment;
import com.finflow.model.Transaction;
import com.finflow.repository.TransactionRepository;
import com.finflow.utility.AuditLogger;
import com.finflow.utility.TransactionValidator;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    private final TransactionValidator validator;
    private final AuditLogger auditLogger;
    private PaymentService paymentService;

    public TransactionService(TransactionRepository transactionRepository, AccountService accountService,
                              TransactionValidator validator, AuditLogger auditLogger) {
        this.transactionRepository = transactionRepository;
        this.accountService = accountService;
        this.validator = validator;
        this.auditLogger = auditLogger;
    }

    public void setPaymentService(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    public Payment transfer(Account source, Beneficiary beneficiary, BigDecimal amount, String method) {
        Transaction transaction = new Transaction(UUID.randomUUID().toString(), source, amount);
        Payment payment = new Payment(transaction, beneficiary, method);
        paymentService.process(payment);
        return payment;
    }

    public void complete(Transaction transaction) {
        if (!validator.isValid(transaction)) {
            transaction.setStatus("REJECTED");
            return;
        }
        accountService.debit(transaction.getSource(), transaction.getAmount());
        transaction.setStatus("COMPLETED");
        transactionRepository.save(transaction);
        auditLogger.log("COMPLETE", transaction.getId());
    }

    public List<Transaction> history(Account account) {
        return transactionRepository.findByAccount(account);
    }
}
