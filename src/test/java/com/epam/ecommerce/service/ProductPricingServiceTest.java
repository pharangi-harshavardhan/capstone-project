package com.epam.ecommerce.service;

import com.epam.ecommerce.model.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProductPricingServiceTest {
    private final ProductPricingService pricingService = new ProductPricingService();

    @Test
    void appliesDiscountThroughTheProductDecorator() {
        Product product = new Product(1L, "Phone", "Electronics", "Sample",
                new BigDecimal("100.00"), 5);

        BigDecimal discountedPrice = pricingService.unitPrice(product, new BigDecimal("15"));

        assertEquals(new BigDecimal("85.00"), discountedPrice);
    }
}
