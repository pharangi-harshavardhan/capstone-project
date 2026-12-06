package com.epam.ecommerce.service;

import com.epam.ecommerce.dto.PageResponse;
import com.epam.ecommerce.dto.ProductDetailsRequest;
import com.epam.ecommerce.exception.NotFoundException;
import com.epam.ecommerce.factory.ProductFactory;
import com.epam.ecommerce.model.Product;
import com.epam.ecommerce.repository.CartRepository;
import com.epam.ecommerce.repository.ProductRepository;
import com.epam.ecommerce.strategy.CategorySearchStrategy;
import com.epam.ecommerce.strategy.NameSearchStrategy;
import com.epam.ecommerce.strategy.PriceRangeSearchStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock private ProductRepository productRepository;
    @Mock private CartRepository cartRepository;
    @Mock private ProductFactory productFactory;
    @Mock private NameSearchStrategy nameSearchStrategy;
    @Mock private CategorySearchStrategy categorySearchStrategy;
    @Mock private PriceRangeSearchStrategy priceRangeSearchStrategy;
    @InjectMocks private ProductService productService;

    private Product phone;

    @BeforeEach
    void setUp() {
        phone = Product.builder().id(1L).name("Phone").category("Electronics")
                .description("Smart phone").price(new BigDecimal("499.99")).stock(5).build();
    }

    @Test
    void createsAndUpdatesProduct() {
        ProductDetailsRequest req = new ProductDetailsRequest("Phone", "Electronics", "Smart phone", new BigDecimal("499.99"), 5);
        when(productFactory.create(req)).thenReturn(phone);
        when(productRepository.save(phone)).thenReturn(phone);
        assertEquals(phone, productService.create(req));

        when(productRepository.findById(1L)).thenReturn(Optional.of(phone));
        ProductDetailsRequest updateReq = new ProductDetailsRequest("Phone Pro", "Electronics", "Upgraded", new BigDecimal("599.99"), 3);
        assertEquals("Phone Pro", productService.update(1L, updateReq).name());
    }

    @Test
    void throwsNotFoundWhenProductDoesNotExist() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> productService.get(99L));
    }

    @Test
    void returnsPageMetadataAndContent() {
        when(productRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(phone)));
        PageResponse<Product> result = productService.findAll(0, 10);
        assertEquals(List.of(phone), result.content());
        assertEquals(1, result.totalElements());
    }

    @Test
    void removesCartReferencesWhenAProductIsDeleted() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(phone));
        productService.delete(1L);
        verify(cartRepository).deleteByProductId(1L);
        verify(productRepository).delete(phone);
    }
}
