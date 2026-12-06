package com.epam.ecommerce.controller;

import com.epam.ecommerce.exception.GlobalExceptionHandler;
import com.epam.ecommerce.model.CartItem;
import com.epam.ecommerce.model.Product;
import com.epam.ecommerce.model.UserAccount;
import com.epam.ecommerce.service.CartService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartController.class)
@Import(GlobalExceptionHandler.class)
class CartControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockitoBean private CartService cartService;

    @Test
    void addToCartAcceptsAValidRequest() throws Exception {
        UserAccount user = new UserAccount(3L, "Alex", "alex@example.com", "hash", null);
        Product product = new Product(7L, "Phone", "Electronics", "Desc", new BigDecimal("100.00"), 10);
        when(cartService.add(eq(3L), any())).thenReturn(new CartItem(user, product, 2));

        mockMvc.perform(post("/api/users/3/cart/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":7,\"quantity\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(3))
                .andExpect(jsonPath("$.productId").value(7))
                .andExpect(jsonPath("$.quantity").value(2));
    }

    @Test
    void rejectsAnInvalidCartQuantity() throws Exception {
        mockMvc.perform(post("/api/users/3/cart/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":7,\"quantity\":0}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(cartService);
    }

    @Test
    void deleteFromCartReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/users/3/cart/items/7"))
                .andExpect(status().isNoContent());
        verify(cartService).remove(3L, 7L);
    }

    @Test
    void cartTotalAcceptsADiscountPercentage() throws Exception {
        when(cartService.total(3L, new BigDecimal("10"))).thenReturn(new BigDecimal("180.00"));
        mockMvc.perform(get("/api/users/3/cart/total").param("discountPercent", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(180.0));
    }

    @Test
    void rejectsDiscountsAboveOneHundredPercent() throws Exception {
        mockMvc.perform(get("/api/users/3/cart/total").param("discountPercent", "101"))
                .andExpect(status().isBadRequest());
    }
}
