package com.example.order.api;

import com.example.order.client.InventoryClient;
import com.example.order.domain.*;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository orders;
    private final InventoryClient inventory;

    public OrderController(OrderRepository orders, InventoryClient inventory) {
        this.orders = orders;
        this.inventory = inventory;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        Order order = new Order(request.customerId());
        for (var item : request.items()) {
            order.addItem(new OrderItem(item.productId(), item.qty(),
                    inventory.priceOf(item.productId())));
        }
        Order saved = orders.save(order);
        return ResponseEntity.created(URI.create("/orders/" + saved.getId()))
                .body(OrderResponse.from(saved));
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable("id") UUID id) {
        return orders.findWithItemsById(id)
                .map(OrderResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }
}