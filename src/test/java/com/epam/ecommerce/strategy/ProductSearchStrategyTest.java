package com.epam.ecommerce.strategy;

import com.epam.ecommerce.model.Product;
import com.epam.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductSearchStrategyTest {
    @Mock private ProductRepository productRepository;

    @Test
    void customSearchStrategyCanBeImplementedWithALambda() {
        Product product = new Product(1L, "Phone", "Electronics", "Sample", new BigDecimal("100.00"), 5);
        ProductSearchStrategy strategy = query -> query.equalsIgnoreCase("phone") ? List.of(product) : List.of();
        assertEquals(List.of(product), strategy.search("PHONE"));
    }

    @Test
    void priceRangeSearchStrategyDelegatesToRepository() {
        Product mid = new Product(2L, "Keyboard", "Electronics", "Mechanical", new BigDecimal("100.00"), 5);
        when(productRepository.findByPriceBetween(new BigDecimal("50"), new BigDecimal("200"))).thenReturn(List.of(mid));

        PriceRangeSearchStrategy strategy = new PriceRangeSearchStrategy(productRepository);
        assertEquals(List.of(mid), strategy.search("50:200"));
        assertThrows(IllegalArgumentException.class, () -> strategy.search(new BigDecimal("200"), new BigDecimal("100")));
        assertThrows(IllegalArgumentException.class, () -> strategy.search("invalid"));
    }
}
