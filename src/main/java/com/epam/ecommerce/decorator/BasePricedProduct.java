package com.epam.ecommerce.decorator;

import java.math.BigDecimal;
import java.util.Objects;

public class BasePricedProduct implements PricedProduct {
    private final BigDecimal price;

    public BasePricedProduct(BigDecimal price) {
        this.price = Objects.requireNonNull(price, "Price is required");
        if (price.signum() < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
    }

    @Override
    public BigDecimal price() {
        return price;
    }
}
