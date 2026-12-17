package tn.iit.shop.product.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductDTO(
    Long id,
    @NotBlank(message = "Name is required") String name,
    @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be positive")
        @Digits(integer = 10, fraction = 2, message = "Use at most 2 decimal places")
        BigDecimal price) {}
