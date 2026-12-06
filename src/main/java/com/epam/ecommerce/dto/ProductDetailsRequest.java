package com.epam.ecommerce.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ProductDetailsRequest(
        @NotBlank String name,
        @NotBlank String category,
        @NotBlank String description,
        @NotNull @DecimalMin("0.01") BigDecimal price,
        @Min(0) int stock
) {
}
