package com.example.payment.messaging;

import java.time.Instant;
import java.util.UUID;

public record PaymentEvent(UUID eventId, UUID orderId, String type, Instant occurredAt) {
}