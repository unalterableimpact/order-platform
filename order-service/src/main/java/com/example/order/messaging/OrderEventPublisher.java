package com.example.order.messaging;

import com.example.order.domain.Order;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class OrderEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(OrderEventPublisher.class);

    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;

    public OrderEventPublisher(KafkaTemplate<String, String> kafka, JsonMapper json) {
        this.kafka = kafka;
        this.json = json;
    }

    public void orderCreated(Order order) {
        var items = order.getItems().stream()
                .map(i -> new OrderEvent.Item(i.getProductId(), i.getQty()))
                .toList();
        var event = new OrderEvent(UUID.randomUUID(), order.getId(), "OrderCreated",
                Instant.now(), order.getTotal(), items);

        kafka.send("order-events", order.getId().toString(), json.writeValueAsString(event))
                .whenComplete((result, error) -> {
                    if (error != null) {
                        log.error("Could not publish OrderCreated for {}", order.getId(), error);
                    }
                });
    }
}