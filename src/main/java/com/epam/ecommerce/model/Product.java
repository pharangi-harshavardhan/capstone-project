package com.epam.ecommerce.model;

import com.epam.ecommerce.exception.ConflictException;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    private int stock;

    @Version
    private Long version;

    protected Product() {}

    public Product(Long id, String name, String category, String description, BigDecimal price, int stock) {
        this.id = id;
        updateDetails(name, category, description, price, stock);
    }

    public static Builder builder() { return new Builder(); }

    public Long id() { return id; }
    public String name() { return name; }
    public String category() { return category; }
    public String description() { return description; }
    public BigDecimal price() { return price; }
    public int stock() { return stock; }

    public void updateDetails(String name, String category, String description, BigDecimal price, int stock) {
        this.name = requireText(name, "Product name");
        this.category = requireText(category, "Product category");
        this.description = requireText(description, "Product description");
        Objects.requireNonNull(price, "Product price is required");
        if (price.signum() <= 0) throw new IllegalArgumentException("Product price must be greater than zero");
        if (stock < 0) throw new IllegalArgumentException("Product stock cannot be negative");
        this.price = price;
        this.stock = stock;
    }

    public void reduceStock(int quantity) {
        if (quantity < 1) throw new IllegalArgumentException("Quantity must be at least one");
        if (this.stock < quantity) throw new ConflictException("Insufficient stock for product: " + id);
        this.stock -= quantity;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required");
        return value.trim();
    }

    public static class Builder {
        private Long id;
        private String name, category, description;
        private BigDecimal price;
        private int stock;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder category(String category) { this.category = category; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder price(BigDecimal price) { this.price = price; return this; }
        public Builder stock(int stock) { this.stock = stock; return this; }
        public Product build() { return new Product(id, name, category, description, price, stock); }
    }
}
