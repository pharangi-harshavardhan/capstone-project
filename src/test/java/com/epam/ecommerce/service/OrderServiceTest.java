package com.epam.ecommerce.service;

import com.epam.ecommerce.exception.ConflictException;
import com.epam.ecommerce.model.CartItem;
import com.epam.ecommerce.model.CustomerOrder;
import com.epam.ecommerce.model.Product;
import com.epam.ecommerce.model.UserAccount;
import com.epam.ecommerce.repository.CartRepository;
import com.epam.ecommerce.repository.OrderRepository;
import com.epam.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock private CartRepository cartRepository;
    @Mock private ProductRepository productRepository;
    @Mock private OrderRepository orderRepository;
    @Mock private UserService userService;
    @Mock private ProductPricingService pricingService;
    @InjectMocks private OrderService orderService;

    private final UserAccount user = new UserAccount(4L, "Alex", "alex@example.com", "hash", null);

    @Test
    void createsOrderSnapshotsAndClearsCart() {
        Product phone = product(1L, "Phone", "100.00", 5);
        when(userService.get(4L)).thenReturn(user);
        when(cartRepository.findByUserIdOrderByProductIdAsc(4L)).thenReturn(List.of(new CartItem(user, phone, 2)));
        when(productRepository.findAllByIdInForUpdate(List.of(1L))).thenReturn(List.of(phone));
        when(pricingService.unitPrice(phone, BigDecimal.ZERO)).thenReturn(new BigDecimal("100.00"));
        when(orderRepository.save(any(CustomerOrder.class))).thenAnswer(inv -> inv.getArgument(0));

        CustomerOrder result = orderService.placeOrder(4L);

        assertEquals(new BigDecimal("200.00"), result.total());
        assertEquals(3, phone.stock());
        verify(cartRepository).deleteByUserId(4L);
    }

    @Test
    void validatesEveryLineBeforeChangingAnyStock() {
        Product available = product(1L, "Phone", "100.00", 5);
        Product unavailable = product(2L, "Tablet", "200.00", 1);
        when(userService.get(4L)).thenReturn(user);
        when(cartRepository.findByUserIdOrderByProductIdAsc(4L)).thenReturn(List.of(
                new CartItem(user, available, 2), new CartItem(user, unavailable, 3)));
        when(productRepository.findAllByIdInForUpdate(List.of(1L, 2L))).thenReturn(List.of(available, unavailable));
        when(pricingService.unitPrice(available, BigDecimal.ZERO)).thenReturn(new BigDecimal("100.00"));

        assertThrows(ConflictException.class, () -> orderService.placeOrder(4L));
        verify(cartRepository, never()).deleteByUserId(4L);
    }

    @Test
    void rejectsAnEmptyCart() {
        when(userService.get(4L)).thenReturn(user);
        when(cartRepository.findByUserIdOrderByProductIdAsc(4L)).thenReturn(List.of());

        assertThrows(ConflictException.class, () -> orderService.placeOrder(4L));
        verifyNoInteractions(orderRepository);
    }

    private Product product(Long id, String name, String price, int stock) {
        return new Product(id, name, "Electronics", "Sample", new BigDecimal(price), stock);
    }
}
