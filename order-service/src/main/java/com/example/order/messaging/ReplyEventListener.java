package com.example.order.messaging;

import com.example.order.domain.Order;
import com.example.order.domain.OrderRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ReplyEventListener {

    private final OrderRepository orders;
    private final JsonMapper json;

    public ReplyEventListener(OrderRepository orders, JsonMapper json) {
        this.orders = orders;
        this.json = json;
    }

    @KafkaListener(topics = {"payment-events", "inventory-events"})
    @Transactional
    public void on(String message) {
        ReplyEvent event = json.readValue(message, ReplyEvent.class);
        orders.findById(event.orderId()).ifPresent(order -> apply(order, event.type()));
    }

    private void apply(Order order, String type) {
        switch (type) {
            case "PaymentCompleted" -> order.confirm();
            case "PaymentFailed" -> order.cancel("PAYMENT_FAILED");
            case "StockRejected" -> order.cancel("OUT_OF_STOCK");
            default -> { } // StockReserved: wait for the payment result
        }
    }
}