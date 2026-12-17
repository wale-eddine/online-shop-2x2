package tn.iit.shop.customer.dto;

import jakarta.validation.constraints.*;

public record CustomerDTO(
    Long id,
    @NotBlank(message = "Name is required") String name,
    @NotBlank(message = "Email is required") @Email(message = "Email must be valid")
        String email) {}
