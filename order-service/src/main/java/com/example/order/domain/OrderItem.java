package com.example.order.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long productId;
    private int qty;
    private BigDecimal price;

    protected OrderItem() {
    }

    public OrderItem(Long productId, int qty, BigDecimal price) {
        this.productId = productId;
        this.qty = qty;
        this.price = price;
    }

    public Long getProductId() { return productId; }
    public int getQty() { return qty; }
    public BigDecimal getPrice() { return price; }
}