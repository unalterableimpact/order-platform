package com.example.order.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String customerId;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    private BigDecimal total = BigDecimal.ZERO;

    @CreationTimestamp
    private Instant createdAt;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "order_id", nullable = false, updatable = false)
    private List<OrderItem> items = new ArrayList<>();

    protected Order() {
    }

    public Order(String customerId) {
        this.customerId = customerId;
        this.status = OrderStatus.PENDING;
    }

    public void addItem(OrderItem item) {
        items.add(item);
        total = total.add(item.getPrice().multiply(BigDecimal.valueOf(item.getQty())));
    }

    public UUID getId() { return id; }
    public String getCustomerId() { return customerId; }
    public OrderStatus getStatus() { return status; }
    public BigDecimal getTotal() { return total; }
    public Instant getCreatedAt() { return createdAt; }
    public List<OrderItem> getItems() { return items; }

    private String cancelReason;

    public void confirm() {
        if (status == OrderStatus.PENDING) {
            status = OrderStatus.CONFIRMED;
        }
    }

    public void cancel(String reason) {
        if (status == OrderStatus.PENDING) {
            status = OrderStatus.CANCELLED;
            cancelReason = reason;
        }
    }
}