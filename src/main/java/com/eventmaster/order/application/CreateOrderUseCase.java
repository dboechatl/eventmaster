package com.eventmaster.order.application;

import com.eventmaster.order.domain.Order;
import com.eventmaster.order.domain.PaymentStrategy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Caso de uso: criação de pedido com pagamento.
 * Implementa o Padrão SAGA: reserva ingresso → processa pagamento → confirma pedido.
 * Compensação: se o pagamento falhar, o ingresso reservado é liberado.
 */
@Service
public class CreateOrderUseCase {

    // Repositório em memória (em produção: JPA/PostgreSQL)
    private final Map<UUID, Order> orders = new HashMap<>();

    public Order execute(UUID customerId, UUID eventId, int quantity,
                         BigDecimal unitPrice, PaymentStrategy paymentStrategy) {

        // SAGA Passo 1: criar pedido
        Order order = new Order(customerId, eventId, quantity, unitPrice);
        order.confirm();

        // SAGA Passo 2: processar pagamento
        String transactionId = paymentStrategy.pay(order.getTotal(), customerId);
        if (transactionId == null || transactionId.isBlank()) {
            order.cancel(); // compensação
            throw new RuntimeException("Pagamento recusado");
        }

        // SAGA Passo 3: finalizar
        order.complete();
        orders.put(order.getId(), order);
        return order;
    }

    public Order findById(UUID id) {
        return orders.get(id);
    }
}
