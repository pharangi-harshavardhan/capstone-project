package com.epam.ecommerce.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "cart_items", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "product_id"}))
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonIgnore
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private UserAccount user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnore
    private Product product;

    @Column(nullable = false)
    private int quantity;

    protected CartItem() {}

    public CartItem(UserAccount user, Product product, int quantity) {
        this.user = Objects.requireNonNull(user, "User is required");
        this.product = Objects.requireNonNull(product, "Product is required");
        setQuantity(quantity);
    }

    @JsonProperty("userId")
    public Long userId() { return user.id(); }

    @JsonProperty("productId")
    public Long productId() { return product.id(); }

    @JsonProperty("quantity")
    public int quantity() { return quantity; }

    @JsonIgnore
    public Product product() { return product; }

    public void setQuantity(int quantity) {
        if (quantity < 1) throw new IllegalArgumentException("Quantity must be at least one");
        this.quantity = quantity;
    }
}
