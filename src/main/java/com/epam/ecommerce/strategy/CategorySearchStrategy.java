package com.epam.ecommerce.strategy;

import com.epam.ecommerce.model.Product;
import com.epam.ecommerce.repository.ProductRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CategorySearchStrategy implements ProductSearchStrategy {
    private final ProductRepository productRepository;

    public CategorySearchStrategy(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public List<Product> search(String value) {
        return productRepository.findByCategoryIgnoreCase(value);
    }
}
