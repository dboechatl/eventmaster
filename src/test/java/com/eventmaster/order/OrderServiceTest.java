package com.eventmaster.order;

import com.eventmaster.order.domain.CreditCardPayment;
import com.eventmaster.order.domain.Order;
import com.eventmaster.order.domain.PaymentStrategy;
import com.eventmaster.order.application.CreateOrderUseCase;
import com.eventmaster.order.domain.PixPayment;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários — Pirâmide de Testes (camada base).
 * Cobre: Order (domínio) + CreateOrderUseCase (aplicação) + PaymentStrategy (GoF).
 */
@DisplayName("Testes Unitários — Order Service")
class OrderServiceTest {

    private final UUID CUSTOMER = UUID.randomUUID();
    private final UUID EVENT    = UUID.randomUUID();

    // ── Order (domínio) ───────────────────────────────────────────────────────

    @Test
    @DisplayName("Novo pedido deve iniciar com status PENDING")
    void novoPedidoIniciaPending() {
        Order order = new Order(CUSTOMER, EVENT, 2, BigDecimal.valueOf(100));
        assertEquals(Order.Status.PENDING, order.getStatus());
    }

    @Test
    @DisplayName("Total deve ser quantidade × preço unitário")
    void totalCalculadoCorretamente() {
        Order order = new Order(CUSTOMER, EVENT, 3, BigDecimal.valueOf(50));
        assertEquals(new BigDecimal("150"), order.getTotal());
    }

    @Test
    @DisplayName("Quantidade zero deve lançar exceção")
    void quantidadeZeroLancaExcecao() {
        assertThrows(IllegalArgumentException.class,
            () -> new Order(CUSTOMER, EVENT, 0, BigDecimal.valueOf(100)));
    }

    @Test
    @DisplayName("PENDING → CONFIRMED deve funcionar")
    void confirmarPedidoPending() {
        Order order = new Order(CUSTOMER, EVENT, 1, BigDecimal.valueOf(100));
        order.confirm();
        assertEquals(Order.Status.CONFIRMED, order.getStatus());
    }

    @Test
    @DisplayName("CONFIRMED → COMPLETED deve funcionar")
    void completarPedidoConfirmado() {
        Order order = new Order(CUSTOMER, EVENT, 1, BigDecimal.valueOf(100));
        order.confirm();
        order.complete();
        assertEquals(Order.Status.COMPLETED, order.getStatus());
    }

    @Test
    @DisplayName("Cancelar pedido COMPLETED deve lançar exceção")
    void cancelarPedidoConcluidoLancaExcecao() {
        Order order = new Order(CUSTOMER, EVENT, 1, BigDecimal.valueOf(100));
        order.confirm();
        order.complete();
        assertThrows(IllegalStateException.class, order::cancel);
    }

    // ── PaymentStrategy (GoF Strategy) ───────────────────────────────────────

    @Test
    @DisplayName("PIX deve retornar transactionId com prefixo PIX-TX-")
    void pixRetornaTransactionId() {
        PaymentStrategy pix = new PixPayment();
        String txId = pix.pay(BigDecimal.valueOf(200), CUSTOMER);
        assertTrue(txId.startsWith("PIX-TX-"));
    }

    @Test
    @DisplayName("Cartão deve retornar transactionId com prefixo CC-TX-")
    void cartaoRetornaTransactionId() {
        PaymentStrategy card = new CreditCardPayment();
        String txId = card.pay(BigDecimal.valueOf(200), CUSTOMER);
        assertTrue(txId.startsWith("CC-TX-"));
    }

    // ── CreateOrderUseCase (SAGA) ─────────────────────────────────────────────

    @Test
    @DisplayName("Pedido deve ser COMPLETED após SAGA bem-sucedida")
    void sagaCriaOrdemCompleta() {
        CreateOrderUseCase useCase = new CreateOrderUseCase();
        PaymentStrategy pix = new PixPayment();
        Order order = useCase.execute(CUSTOMER, EVENT, 2, BigDecimal.valueOf(100), pix);
        assertEquals(Order.Status.COMPLETED, order.getStatus());
    }

    @Test
    @DisplayName("Pagamento nulo deve cancelar o pedido (compensação SAGA)")
    void pagamentoFalhoCompensaSaga() {
        CreateOrderUseCase useCase = new CreateOrderUseCase();
        PaymentStrategy falha = (amount, customerId) -> ""; // retorna vazio = falha
        assertThrows(RuntimeException.class,
            () -> useCase.execute(CUSTOMER, EVENT, 1, BigDecimal.valueOf(100), falha));
    }
}
