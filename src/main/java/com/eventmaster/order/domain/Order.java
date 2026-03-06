package com.eventmaster.order.domain;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Entidade de domínio: representa um pedido de ingresso.
 * Encapsula as regras de negócio do ciclo de vida do pedido.
 */
public class Order {

    public enum Status { PENDING, CONFIRMED, COMPLETED, CANCELLED }

    private final UUID id = UUID.randomUUID();
    private final UUID customerId;
    private final UUID eventId;
    private final int quantity;
    private final BigDecimal unitPrice;
    private Status status = Status.PENDING;

    public Order(UUID customerId, UUID eventId, int quantity, BigDecimal unitPrice) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantidade deve ser positiva");
        if (unitPrice.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Preço não pode ser negativo");
        this.customerId = customerId;
        this.eventId    = eventId;
        this.quantity   = quantity;
        this.unitPrice  = unitPrice;
    }

    public void confirm()  {
        if (status != Status.PENDING) throw new IllegalStateException("Pedido não está pendente");
        this.status = Status.CONFIRMED;
    }

    public void complete() {
        if (status != Status.CONFIRMED) throw new IllegalStateException("Pedido não está confirmado");
        this.status = Status.COMPLETED;
    }

    public void cancel() {
        if (status == Status.COMPLETED) throw new IllegalStateException("Pedido já concluído");
        this.status = Status.CANCELLED;
    }

    public BigDecimal getTotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }

    public UUID getId()          { return id; }
    public UUID getCustomerId()  { return customerId; }
    public UUID getEventId()     { return eventId; }
    public int getQuantity()     { return quantity; }
    public Status getStatus()    { return status; }
}
