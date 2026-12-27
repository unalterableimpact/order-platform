package com.example.order.api;

import com.example.order.domain.Order;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(UUID id, String customerId, String status,
                            BigDecimal total, Instant createdAt, List<Item> items) {

    public record Item(Long productId, int qty, BigDecimal price) {
    }

    static OrderResponse from(Order o) {
        return new OrderResponse(o.getId(), o.getCustomerId(), o.getStatus().name(),
                o.getTotal(), o.getCreatedAt(),
                o.getItems().stream()
                        .map(i -> new Item(i.getProductId(), i.getQty(), i.getPrice()))
                        .toList());
    }
}