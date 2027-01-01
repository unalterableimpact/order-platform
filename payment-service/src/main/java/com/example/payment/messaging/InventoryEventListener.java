package com.example.payment.messaging;

import com.example.payment.domain.Payment;
import com.example.payment.domain.PaymentRepository;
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
public class InventoryEventListener {

    private final PaymentRepository payments;
    private final FakePaymentGateway gateway;
    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;

    public InventoryEventListener(PaymentRepository payments, FakePaymentGateway gateway,
                                  KafkaTemplate<String, String> kafka, JsonMapper json) {
        this.payments = payments;
        this.gateway = gateway;
        this.kafka = kafka;
        this.json = json;
    }

    @Bean
    static NewTopic paymentEvents() {
        return TopicBuilder.name("payment-events").partitions(3).replicas(1).build();
    }

    @KafkaListener(topics = "inventory-events")
    public void on(String message) {
        InventoryEvent event = json.readValue(message, InventoryEvent.class);
        if (!"StockReserved".equals(event.type())) {
            return;
        }

        Payment payment = payments.findByOrderId(event.orderId()).orElseGet(() ->
                payments.save(new Payment(event.orderId(), event.total(),
                        gateway.charge(event.total()) ? "COMPLETED" : "FAILED")));

        String type = "COMPLETED".equals(payment.getStatus()) ? "PaymentCompleted" : "PaymentFailed";
        var reply = new PaymentEvent(UUID.randomUUID(), event.orderId(), type, Instant.now());
        kafka.send("payment-events", event.orderId().toString(), json.writeValueAsString(reply));
    }
}