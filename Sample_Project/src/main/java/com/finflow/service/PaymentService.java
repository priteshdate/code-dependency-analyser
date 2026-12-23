package com.finflow.service;

import com.finflow.model.Payment;
import com.finflow.model.Transaction;
import com.finflow.model.User;
import com.finflow.payment.PaymentGateway;
import com.finflow.utility.AuditLogger;
import com.finflow.utility.TransactionValidator;

public class PaymentService {
    private final TransactionService transactionService;
    private final NotificationService notificationService;
    private final PaymentGateway upiGateway;
    private final PaymentGateway cardGateway;
    private final TransactionValidator validator;
    private final AuditLogger auditLogger;

    public PaymentService(TransactionService transactionService, NotificationService notificationService,
                          PaymentGateway upiGateway, PaymentGateway cardGateway,
                          TransactionValidator validator, AuditLogger auditLogger) {
        this.transactionService = transactionService;
        this.notificationService = notificationService;
        this.upiGateway = upiGateway;
        this.cardGateway = cardGateway;
        this.validator = validator;
        this.auditLogger = auditLogger;
    }

    public boolean process(Payment payment) {
        if (!validator.isValid(payment)) {
            return false;
        }
        PaymentGateway gateway = "UPI".equals(payment.getMethod()) ? upiGateway : cardGateway;
        if (!gateway.charge(payment)) {
            return false;
        }
        Transaction transaction = payment.getTransaction();
        transactionService.complete(transaction);
        User payer = transaction.getSource().getOwner();
        notificationService.notifyUser(payer.getId(), "Payment " + transaction.getStatus());
        auditLogger.log("PAYMENT", transaction.getId());
        return true;
    }
}
