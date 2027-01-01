package com.example.order.api;

import com.example.order.client.InventoryClient;
import com.example.order.domain.Order;
import com.example.order.domain.OrderItem;
import com.example.order.domain.OrderRepository;
import com.example.order.messaging.OrderEventPublisher;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository orders;
    private final InventoryClient inventory;
    private final OrderEventPublisher events;

    public OrderController(OrderRepository orders, InventoryClient inventory,
                           OrderEventPublisher events) {
        this.orders = orders;
        this.inventory = inventory;
        this.events = events;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request,
                                                @AuthenticationPrincipal Jwt jwt) {
        Order order = new Order(jwt.getSubject());
        for (var item : request.items()) {
            order.addItem(new OrderItem(item.productId(), item.qty(),
                    inventory.priceOf(item.productId(), jwt.getTokenValue())));
        }
        Order saved = orders.save(order);
        events.orderCreated(saved);
        return ResponseEntity.created(URI.create("/orders/" + saved.getId()))
                .body(OrderResponse.from(saved));
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable("id") UUID id, @AuthenticationPrincipal Jwt jwt) {
        return orders.findWithItemsById(id)
                .filter(o -> o.getCustomerId().equals(jwt.getSubject()))
                .map(OrderResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }
}