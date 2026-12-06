package com.epam.ecommerce.service;

import com.epam.ecommerce.dto.AddToCartRequest;
import com.epam.ecommerce.dto.CartSummaryResponse;
import com.epam.ecommerce.exception.ConflictException;
import com.epam.ecommerce.model.CartItem;
import com.epam.ecommerce.model.Product;
import com.epam.ecommerce.model.UserAccount;
import com.epam.ecommerce.repository.CartRepository;
import com.epam.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {
    @Mock private CartRepository cartRepository;
    @Mock private ProductRepository productRepository;
    @Mock private UserService userService;
    @Mock private ProductPricingService pricingService;
    @InjectMocks private CartService cartService;

    private final UserAccount user = new UserAccount(3L, "Alex", "alex@example.com", "hash", null);

    @Test
    void addsToTheExistingQuantity() {
        Product product = productWithStock(5);
        when(userService.get(3L)).thenReturn(user);
        when(productRepository.findById(7L)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserIdAndProductId(3L, 7L))
                .thenReturn(Optional.of(new CartItem(user, product, 2)));
        when(cartRepository.save(any(CartItem.class))).thenAnswer(inv -> inv.getArgument(0));

        CartItem result = cartService.add(3L, new AddToCartRequest(7L, 2));
        assertEquals(4, result.quantity());
    }

    @Test
    void rejectsQuantityThatWouldExceedAvailableStock() {
        Product product = productWithStock(3);
        when(userService.get(3L)).thenReturn(user);
        when(productRepository.findById(7L)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserIdAndProductId(3L, 7L))
                .thenReturn(Optional.of(new CartItem(user, product, 2)));

        assertThrows(ConflictException.class, () -> cartService.add(3L, new AddToCartRequest(7L, 2)));
        verify(cartRepository, never()).save(any());
    }

    @Test
    void removesTheSelectedProductFromTheCart() {
        cartService.remove(3L, 7L);
        verify(userService).get(3L);
        verify(cartRepository).deleteByUserIdAndProductId(3L, 7L);
    }

    @Test
    void calculatesTheCartTotalUsingTheDiscountDecoratorPricing() {
        Product product = productWithStock(5);
        when(cartRepository.findByUserIdOrderByProductIdAsc(3L)).thenReturn(List.of(new CartItem(user, product, 2)));
        when(pricingService.unitPrice(product, new BigDecimal("10"))).thenReturn(new BigDecimal("90.00"));

        BigDecimal total = cartService.total(3L, new BigDecimal("10"));
        assertEquals(new BigDecimal("180.00"), total);
    }

    @Test
    void buildsAReadableCartSummary() {
        Product product = productWithStock(5);
        when(cartRepository.findByUserIdOrderByProductIdAsc(3L)).thenReturn(List.of(new CartItem(user, product, 2)));
        when(pricingService.unitPrice(product, BigDecimal.ZERO)).thenReturn(new BigDecimal("100.00"));

        CartSummaryResponse summary = cartService.summary(3L, BigDecimal.ZERO);
        assertEquals(new BigDecimal("200.00"), summary.total());
        assertTrue(summary.summary().contains("Phone x 2"));
    }

    private Product productWithStock(int stock) {
        return new Product(7L, "Phone", "Electronics", "Sample", new BigDecimal("100.00"), stock);
    }
}
