package com.finflow.payment;

import com.finflow.model.Payment;
import com.finflow.utility.AuditLogger;

public class UpiPaymentGateway implements PaymentGateway {
    private final AuditLogger auditLogger;

    public UpiPaymentGateway(AuditLogger auditLogger) {
        this.auditLogger = auditLogger;
    }

    @Override
    public boolean charge(Payment payment) {
        auditLogger.log("UPI_CHARGE", payment.getTransaction().getId());
        return true;
    }
}
