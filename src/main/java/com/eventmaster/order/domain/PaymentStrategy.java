package com.eventmaster.order.domain;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Padrão Strategy (GoF) para métodos de pagamento.
 * Princípio Open/Closed: novos métodos = nova classe, sem alterar código existente.
 */
public interface PaymentStrategy {
    String pay(BigDecimal amount, UUID customerId);
}
