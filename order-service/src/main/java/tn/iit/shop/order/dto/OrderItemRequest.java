package tn.iit.shop.order.dto;

import jakarta.validation.constraints.*;

public record OrderItemRequest(
    @NotNull(message = "Product id is required") @Positive Long productId,
    @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be positive")
        Integer quantity) {}
