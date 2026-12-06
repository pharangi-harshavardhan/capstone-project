package com.epam.ecommerce.factory;

import com.epam.ecommerce.dto.ProductDetailsRequest;
import com.epam.ecommerce.model.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductFactory {
    public Product create(ProductDetailsRequest request) {
        return Product.builder()
                .name(request.name())
                .category(request.category())
                .description(request.description())
                .price(request.price())
                .stock(request.stock())
                .build();
    }
}
