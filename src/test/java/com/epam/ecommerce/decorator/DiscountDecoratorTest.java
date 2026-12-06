package com.epam.ecommerce.decorator;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class DiscountDecoratorTest {
    @Test
    void appliesPercentageDiscountAndRoundsToTwoDecimalPlaces() {
        PricedProduct original = new BasePricedProduct(new BigDecimal("100.00"));
        PricedProduct discounted = new DiscountDecorator(original, new BigDecimal("10"));

        assertEquals(0, new BigDecimal("90.00").compareTo(discounted.price()));
    }

    @Test
    void rejectsDiscountOutsideTheValidRange() {
        PricedProduct original = new BasePricedProduct(new BigDecimal("100.00"));

        assertThrows(IllegalArgumentException.class,
                () -> new DiscountDecorator(original, new BigDecimal("101")));
    }
}
