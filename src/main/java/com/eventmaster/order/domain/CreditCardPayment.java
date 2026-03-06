package com.eventmaster.order.domain;

import java.math.BigDecimal;
import java.util.UUID;

public class CreditCardPayment implements PaymentStrategy {
    @Override
    public String pay(BigDecimal amount, UUID customerId) {
        return "CC-TX-" + customerId.toString().substring(0, 8).toUpperCase();
    }
}
