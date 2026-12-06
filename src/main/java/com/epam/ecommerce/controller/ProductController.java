package com.epam.ecommerce.controller;

import com.epam.ecommerce.dto.PageResponse;
import com.epam.ecommerce.dto.ProductDetailsRequest;
import com.epam.ecommerce.dto.ProductResponse;
import com.epam.ecommerce.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@RestController
@Validated
@RequestMapping("/api/products")
@Tag(name = "Products", description = "Product catalog management and strategy-based search")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    @Operation(summary = "Add a new product")
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductDetailsRequest request) {
        ProductResponse response = ProductResponse.from(productService.create(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "List all products with pagination")
    public PageResponse<ProductResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size) {
        return productService.findAll(page, size).map(ProductResponse::from);
    }

    @GetMapping("/categories")
    @Operation(summary = "List distinct product categories")
    public Set<String> categories() {
        return productService.findAllCategories();
    }

    @GetMapping("/{productId}")
    @Operation(summary = "Get a product by ID")
    public ProductResponse get(@PathVariable @Positive Long productId) {
        return ProductResponse.from(productService.get(productId));
    }

    @PutMapping("/{productId}")
    @Operation(summary = "Update product details")
    public ProductResponse update(@PathVariable @Positive Long productId,
                                  @Valid @RequestBody ProductDetailsRequest request) {
        return ProductResponse.from(productService.update(productId, request));
    }

    @DeleteMapping("/{productId}")
    @Operation(summary = "Delete a product")
    public ResponseEntity<Void> delete(@PathVariable @Positive Long productId) {
        productService.delete(productId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search/name")
    @Operation(summary = "Search products by name (case-insensitive)")
    public List<ProductResponse> searchByName(@RequestParam @NotBlank String value) {
        return productService.searchByName(value).stream().map(ProductResponse::from).toList();
    }

    @GetMapping("/search/category")
    @Operation(summary = "Search products by category (case-insensitive)")
    public List<ProductResponse> searchByCategory(@RequestParam @NotBlank String value) {
        return productService.searchByCategory(value).stream().map(ProductResponse::from).toList();
    }

    @GetMapping("/search/price")
    @Operation(summary = "Search products within an inclusive price range")
    public List<ProductResponse> searchByPrice(
            @RequestParam @DecimalMin("0.00") BigDecimal min,
            @RequestParam @DecimalMin("0.00") BigDecimal max) {
        return productService.searchByPrice(min, max).stream().map(ProductResponse::from).toList();
    }
}
