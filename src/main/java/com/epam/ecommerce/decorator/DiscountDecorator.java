package com.epam.ecommerce.decorator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Adds a percentage discount without changing the wrapped pricing implementation. */
public class DiscountDecorator implements PricedProduct {
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    private final PricedProduct wrappedProduct;
    private final BigDecimal discountPercentage;

    public DiscountDecorator(PricedProduct wrappedProduct, BigDecimal discountPercentage) {
        this.wrappedProduct = Objects.requireNonNull(wrappedProduct, "Wrapped product is required");
        this.discountPercentage = Objects.requireNonNull(discountPercentage, "Discount is required");
        if (discountPercentage.signum() < 0 || discountPercentage.compareTo(ONE_HUNDRED) > 0) {
            throw new IllegalArgumentException("Discount must be between 0 and 100 percent");
        }
    }

    @Override
    public BigDecimal price() {
        BigDecimal discountedPercentage = ONE_HUNDRED.subtract(discountPercentage);
        return wrappedProduct.price()
                .multiply(discountedPercentage)
                .divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
    }
}
