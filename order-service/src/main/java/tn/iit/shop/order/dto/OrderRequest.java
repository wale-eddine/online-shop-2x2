package tn.iit.shop.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record OrderRequest(
    @NotNull(message = "Customer id is required") @Positive Long customerId,
    @NotEmpty(message = "At least one item is required")
        List<@NotNull @Valid OrderItemRequest> items) {}
