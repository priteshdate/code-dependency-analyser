package com.finflow.payment;

import com.finflow.model.Payment;
import com.finflow.utility.AuditLogger;

public class CardPaymentGateway implements PaymentGateway {
    private final AuditLogger auditLogger;

    public CardPaymentGateway(AuditLogger auditLogger) {
        this.auditLogger = auditLogger;
    }

    @Override
    public boolean charge(Payment payment) {
        auditLogger.log("CARD_CHARGE", payment.getTransaction().getId());
        return true;
    }
}
