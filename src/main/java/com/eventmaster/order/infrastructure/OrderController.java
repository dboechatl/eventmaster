package com.eventmaster.order.infrastructure;

import com.eventmaster.order.application.CreateOrderUseCase;
import com.eventmaster.order.domain.Order;
import com.eventmaster.order.domain.PixPayment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/**
 * Adapter de entrada REST.
 * Segurança: em produção, @AuthenticationPrincipal Jwt extrai o customerId do token JWT.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final CreateOrderUseCase createOrder;

    public OrderController(CreateOrderUseCase createOrder) {
        this.createOrder = createOrder;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        UUID customerId = UUID.fromString((String) body.get("customerId"));
        UUID eventId    = UUID.fromString((String) body.get("eventId"));
        int  quantity   = (int) body.get("quantity");
        BigDecimal price = new BigDecimal(body.get("unitPrice").toString());

        Order order = createOrder.execute(customerId, eventId, quantity, price, new PixPayment());

        return ResponseEntity.ok(Map.of(
            "orderId", order.getId(),
            "total",   order.getTotal(),
            "status",  order.getStatus()
        ));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("UP");
    }
}
