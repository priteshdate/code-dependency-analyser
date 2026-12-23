package com.finflow.payment;

import com.finflow.model.Payment;

public interface PaymentGateway {
    boolean charge(Payment payment);
}
