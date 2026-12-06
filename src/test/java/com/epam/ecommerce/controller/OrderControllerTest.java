package com.epam.ecommerce.controller;

import com.epam.ecommerce.exception.GlobalExceptionHandler;
import com.epam.ecommerce.model.CustomerOrder;
import com.epam.ecommerce.model.UserAccount;
import com.epam.ecommerce.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
@Import(GlobalExceptionHandler.class)
class OrderControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockitoBean private OrderService orderService;

    @Test
    void placesAnOrderWithTheRequestedDiscount() throws Exception {
        UserAccount user = new UserAccount(4L, "Alex", "alex@example.com", "hash", null);
        CustomerOrder order = new CustomerOrder.Builder()
                .user(user)
                .items(List.of(new CustomerOrder.OrderLine(1L, "Phone",
                        new BigDecimal("90.00"), 2, new BigDecimal("180.00"))))
                .status("PLACED")
                .build();
        when(orderService.placeOrder(4L, new BigDecimal("10"))).thenReturn(order);

        mockMvc.perform(post("/api/users/4/orders").param("discountPercent", "10"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(180.0))
                .andExpect(jsonPath("$.items[0].unitPrice").value(90.0));
    }
}
