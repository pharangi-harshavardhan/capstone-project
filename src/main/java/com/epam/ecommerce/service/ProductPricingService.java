package com.epam.ecommerce.service;

import com.epam.ecommerce.decorator.BasePricedProduct;
import com.epam.ecommerce.decorator.DiscountDecorator;
import com.epam.ecommerce.decorator.PricedProduct;
import com.epam.ecommerce.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Objects;

/** Applies optional discounts through the Decorator abstraction used by cart and checkout. */
@Service
public class ProductPricingService {
    public BigDecimal unitPrice(Product product, BigDecimal discountPercentage) {
        Objects.requireNonNull(product, "Product is required");
        PricedProduct basePrice = new BasePricedProduct(product.price());
        return new DiscountDecorator(basePrice, discountPercentage).price();
    }
}
