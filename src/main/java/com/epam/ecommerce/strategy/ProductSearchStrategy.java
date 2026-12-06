package com.epam.ecommerce.strategy;

import com.epam.ecommerce.model.Product;

import java.util.List;

@FunctionalInterface
public interface ProductSearchStrategy {
    List<Product> search(String value);
}
