package com.example.order.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record CreateOrderRequest(@NotEmpty List<@Valid Item> items) {

    public record Item(@NotNull Long productId, @Min(1) int qty) {
    }
}