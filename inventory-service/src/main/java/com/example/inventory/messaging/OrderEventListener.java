package com.example.inventory.messaging;

import java.time.Instant;
import java.util.UUID;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class OrderEventListener {

    private final StockService stock;
    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;

    public OrderEventListener(StockService stock, KafkaTemplate<String, String> kafka,
                              JsonMapper json) {
        this.stock = stock;
        this.kafka = kafka;
        this.json = json;
    }

    @Bean
    static NewTopic inventoryEvents() {
        return TopicBuilder.name("inventory-events").partitions(3).replicas(1).build();
    }

    @KafkaListener(topics = "order-events")
    public void on(String message) {
        OrderEvent event = json.readValue(message, OrderEvent.class);
        if (!"OrderCreated".equals(event.type())) {
            return;
        }

        String result = "StockReserved";
        try {
            stock.reserve(event.items());
        } catch (StockService.OutOfStockException e) {
            result = "StockRejected";
        }

        var reply = new InventoryEvent(UUID.randomUUID(), event.orderId(), result,
                Instant.now(), event.total());
        kafka.send("inventory-events", event.orderId().toString(), json.writeValueAsString(reply));
    }
}