package com.epam.ecommerce.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AddToCartRequest(@NotNull @Min(1) Long productId, @Min(1) int quantity) {
}
