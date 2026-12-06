package com.epam.ecommerce.controller;

import com.epam.ecommerce.model.CustomerOrder;
import com.epam.ecommerce.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@Validated
@RequestMapping("/api/users/{userId}/orders")
@Tag(name = "Orders", description = "Order placement and historical order lookup")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @Operation(summary = "Place an order from current cart contents")
    public ResponseEntity<CustomerOrder> place(
            @PathVariable @Positive Long userId,
            @RequestParam(defaultValue = "0") @DecimalMin("0") @DecimalMax("100") BigDecimal discountPercent) {
        CustomerOrder order = orderService.placeOrder(userId, discountPercent);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @GetMapping
    @Operation(summary = "View user order history")
    public List<CustomerOrder> history(@PathVariable @Positive Long userId) {
        return orderService.history(userId);
    }
}
