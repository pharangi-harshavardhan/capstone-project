package com.epam.ecommerce.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "customer_orders")
public class CustomerOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty("id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private UserAccount user;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "order_lines", joinColumns = @JoinColumn(name = "order_id"))
    @JsonProperty("items")
    private List<OrderLine> items = new ArrayList<>();

    @Column(nullable = false)
    @JsonProperty("total")
    private BigDecimal total;

    @Column(nullable = false)
    @JsonProperty("status")
    private String status;

    @Column(name = "created_at", nullable = false)
    @JsonProperty("createdAt")
    private LocalDateTime createdAt;

    protected CustomerOrder() {}

    public CustomerOrder(Long id, UserAccount user, List<OrderLine> items, BigDecimal total,
                         String status, LocalDateTime createdAt) {
        this.id = id;
        this.user = Objects.requireNonNull(user, "User is required");
        Objects.requireNonNull(items, "Order items are required");
        if (items.isEmpty()) throw new IllegalArgumentException("An order must contain at least one item");
        this.items = new ArrayList<>(items);
        this.total = Objects.requireNonNull(total, "Order total is required");
        if (total.signum() < 0) throw new IllegalArgumentException("Order total cannot be negative");
        this.status = Objects.requireNonNullElse(status, "PLACED");
        this.createdAt = Objects.requireNonNullElseGet(createdAt, LocalDateTime::now);
    }

    public Long id() { return id; }
    @JsonProperty("userId")
    public Long userId() { return user.id(); }
    public List<OrderLine> items() { return List.copyOf(items); }
    public BigDecimal total() { return total; }
    public String status() { return status; }
    public LocalDateTime createdAt() { return createdAt; }

    @Embeddable
    public record OrderLine(
            @Column(name = "product_id", nullable = false) Long productId,
            @Column(name = "product_name", nullable = false) String productName,
            @Column(name = "unit_price", nullable = false) BigDecimal unitPrice,
            @Column(nullable = false) int quantity,
            @Column(name = "line_total", nullable = false) BigDecimal lineTotal
    ) {
        public OrderLine {
            if (productId == null || productId < 1 || quantity < 1) {
                throw new IllegalArgumentException("Order line product and quantity must be valid");
            }
            if (productName == null || productName.isBlank()) {
                throw new IllegalArgumentException("Order line product name is required");
            }
            Objects.requireNonNull(unitPrice, "Unit price is required");
            Objects.requireNonNull(lineTotal, "Line total is required");
        }
    }

    public static class Builder {
        private UserAccount user;
        private List<OrderLine> items = List.of();
        private String status = "PLACED";

        public Builder user(UserAccount user) { this.user = user; return this; }
        public Builder items(List<OrderLine> items) { this.items = items; return this; }
        public Builder status(String status) { this.status = status; return this; }

        public CustomerOrder build() {
            List<OrderLine> orderItems = List.copyOf(Objects.requireNonNull(items, "Order items are required"));
            BigDecimal total = orderItems.stream().map(OrderLine::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            return new CustomerOrder(null, user, orderItems, total, status, LocalDateTime.now());
        }
    }
}
