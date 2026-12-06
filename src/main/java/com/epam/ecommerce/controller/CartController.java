package com.epam.ecommerce.controller;

import com.epam.ecommerce.dto.AddToCartRequest;
import com.epam.ecommerce.dto.CartSummaryResponse;
import com.epam.ecommerce.model.CartItem;
import com.epam.ecommerce.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@Validated
@RequestMapping("/api/users/{userId}/cart")
@Tag(name = "Shopping Cart", description = "Cart item management and Decorator-based price calculation")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/items")
    @Operation(summary = "Add item to user cart")
    public CartItem add(@PathVariable @Positive Long userId,
                        @Valid @RequestBody AddToCartRequest request) {
        return cartService.add(userId, request);
    }

    @GetMapping("/items")
    @Operation(summary = "View items in user cart")
    public List<CartItem> view(@PathVariable @Positive Long userId) {
        return cartService.view(userId);
    }

    @DeleteMapping("/items/{productId}")
    @Operation(summary = "Remove item from user cart")
    public ResponseEntity<Void> remove(@PathVariable @Positive Long userId,
                                       @PathVariable @Positive Long productId) {
        cartService.remove(userId, productId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/total")
    @Operation(summary = "Calculate total cart price with optional discount")
    public BigDecimal total(@PathVariable @Positive Long userId,
                            @RequestParam(defaultValue = "0") @DecimalMin("0")
                            @DecimalMax("100") BigDecimal discountPercent) {
        return cartService.total(userId, discountPercent);
    }

    @GetMapping("/summary")
    @Operation(summary = "Generate formatted cart summary with optional discount")
    public CartSummaryResponse summary(@PathVariable @Positive Long userId,
                                       @RequestParam(defaultValue = "0") @DecimalMin("0")
                                       @DecimalMax("100") BigDecimal discountPercent) {
        return cartService.summary(userId, discountPercent);
    }
}
