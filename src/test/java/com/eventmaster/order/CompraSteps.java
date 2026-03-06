package com.eventmaster.order;

import com.eventmaster.order.application.CreateOrderUseCase;
import com.eventmaster.order.domain.Order;
import com.eventmaster.order.domain.PixPayment;
import io.cucumber.java.pt.*;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes BDD — Pirâmide de Testes (camada de comportamento).
 * Linguagem do negócio, legível por stakeholders não-técnicos.
 */
public class CompraSteps {

    private final CreateOrderUseCase useCase = new CreateOrderUseCase();
    private final UUID customerId = UUID.randomUUID();
    private final UUID eventId    = UUID.randomUUID();

    private BigDecimal unitPrice;
    private Order order;
    private Exception erro;

    @Dado("que o evento custa R${double} por ingresso")
    public void eventoCusta(double preco) {
        this.unitPrice = BigDecimal.valueOf(preco);
    }

    @Quando("o cliente comprar {int} ingressos via PIX")
    public void clienteCompra(int quantidade) {
        order = useCase.execute(customerId, eventId, quantidade, unitPrice, new PixPayment());
    }

    @Quando("o pagamento for recusado")
    public void pagamentoRecusado() {
        try {
            useCase.execute(customerId, eventId, 1, unitPrice, (amt, id) -> "");
        } catch (Exception e) {
            erro = e;
        }
    }

    @Então("o pedido deve estar com status COMPLETED")
    public void pedidoCompleted() {
        assertEquals(Order.Status.COMPLETED, order.getStatus());
    }

    @E("o total deve ser R${double}")
    public void totalDeve(double totalEsperado) {
        assertEquals(0, order.getTotal().compareTo(BigDecimal.valueOf(totalEsperado)));
    }

    @Então("o sistema deve lançar um erro de pagamento")
    public void erroLancado() {
        assertNotNull(erro, "Deveria ter lançado exceção");
        assertInstanceOf(RuntimeException.class, erro);
    }
}
