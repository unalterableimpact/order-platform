package com.example.inventory.messaging;

import com.example.inventory.product.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    private final ProductRepository products;

    public StockService(ProductRepository products) {
        this.products = products;
    }

    @Transactional
    public void reserve(List<OrderEvent.Item> items) {
        for (var item : items) {
            if (products.reserve(item.productId(), item.qty()) == 0) {
                throw new OutOfStockException();
            }
        }
    }

    public static class OutOfStockException extends RuntimeException {
    }
}