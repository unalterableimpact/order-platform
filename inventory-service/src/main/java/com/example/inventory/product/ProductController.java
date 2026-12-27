package com.example.inventory.product;

import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository products;

    public ProductController(ProductRepository products) {
        this.products = products;
    }

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable("id") Long id) {
        Product p = products.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Product.java not found"));
        return new ProductResponse(p.getId(), p.getName(), p.getPrice(), p.getAvailable());
    }

    public record ProductResponse(Long id, String name, BigDecimal price, int available) {
    }
}