package com.example.order.client;

import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class InventoryClient {

    private final RestClient restClient;

    public InventoryClient(@Value("${inventory.url:http://localhost:8082}") String url) {
        this.restClient = RestClient.builder().baseUrl(url).build();
    }

    public BigDecimal priceOf(Long productId, String token) {
        try {
            return restClient.get()
                    .uri("/products/{id}", productId)
                    .headers(h -> h.setBearerAuth(token))
                    .retrieve()
                    .body(Product.class)
                    .price();
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown product " + productId);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Inventory is unavailable");
        }
    }

    record Product(Long id, BigDecimal price) {
    }
}