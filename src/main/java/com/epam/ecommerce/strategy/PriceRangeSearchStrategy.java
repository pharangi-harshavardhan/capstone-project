package com.epam.ecommerce.strategy;

import com.epam.ecommerce.model.Product;
import com.epam.ecommerce.repository.ProductRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class PriceRangeSearchStrategy implements ProductSearchStrategy {
    private final ProductRepository productRepository;

    public PriceRangeSearchStrategy(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public List<Product> search(String value) {
        if (value == null || !value.contains(":")) {
            throw new IllegalArgumentException("Price range must be formatted as min:max");
        }
        String[] parts = value.split(":", 2);
        try {
            BigDecimal min = new BigDecimal(parts[0].trim());
            BigDecimal max = new BigDecimal(parts[1].trim());
            return search(min, max);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Price range bounds must be valid numbers");
        }
    }

    public List<Product> search(BigDecimal min, BigDecimal max) {
        if (min == null || max == null || min.signum() < 0 || max.signum() < 0) {
            throw new IllegalArgumentException("Price range values must be zero or greater");
        }
        if (min.compareTo(max) > 0) {
            throw new IllegalArgumentException("Minimum price cannot exceed maximum price");
        }
        return productRepository.findByPriceBetween(min, max);
    }
}
