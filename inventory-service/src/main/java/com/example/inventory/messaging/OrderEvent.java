package com.example.inventory.messaging;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderEvent(UUID eventId, UUID orderId, String type, Instant occurredAt,
                         BigDecimal total, List<Item> items) {

    public record Item(Long productId, int qty) {
    }
}