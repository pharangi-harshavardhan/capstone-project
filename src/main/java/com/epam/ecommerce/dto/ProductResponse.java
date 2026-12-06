package com.epam.ecommerce.dto;

import com.epam.ecommerce.model.Product;

import java.math.BigDecimal;

public record ProductResponse(Long id, String name, String category, String description,
                              BigDecimal price, int stock) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(product.id(), product.name(), product.category(),
                product.description(), product.price(), product.stock());
    }
}
