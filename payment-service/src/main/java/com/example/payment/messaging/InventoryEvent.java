package com.example.payment.messaging;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record InventoryEvent(UUID eventId, UUID orderId, String type,
                             Instant occurredAt, BigDecimal total) {
}