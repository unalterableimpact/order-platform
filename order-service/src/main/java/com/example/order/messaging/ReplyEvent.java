package com.example.order.messaging;

import java.time.Instant;
import java.util.UUID;

public record ReplyEvent(UUID eventId, UUID orderId, String type, Instant occurredAt) {
}