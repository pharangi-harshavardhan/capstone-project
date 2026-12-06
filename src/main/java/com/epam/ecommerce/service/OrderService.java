package com.epam.ecommerce.service;

import com.epam.ecommerce.exception.ConflictException;
import com.epam.ecommerce.exception.NotFoundException;
import com.epam.ecommerce.model.CartItem;
import com.epam.ecommerce.model.CustomerOrder;
import com.epam.ecommerce.model.Product;
import com.epam.ecommerce.model.UserAccount;
import com.epam.ecommerce.repository.CartRepository;
import com.epam.ecommerce.repository.OrderRepository;
import com.epam.ecommerce.repository.ProductRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class OrderService {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final UserService userService;
    private final ProductPricingService pricingService;

    public OrderService(CartRepository cartRepository,
                        ProductRepository productRepository,
                        OrderRepository orderRepository,
                        UserService userService,
                        ProductPricingService pricingService) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.userService = userService;
        this.pricingService = pricingService;
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public CustomerOrder placeOrder(Long userId) {
        return placeOrder(userId, BigDecimal.ZERO);
    }

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public CustomerOrder placeOrder(Long userId, BigDecimal discountPercentage) {
        UserAccount user = userService.get(userId);
        List<CartItem> cartItems = cartRepository.findByUserIdOrderByProductIdAsc(userId);
        if (cartItems.isEmpty()) {
            throw new ConflictException("Cannot place an order with an empty cart");
        }

        List<Long> productIds = cartItems.stream().map(CartItem::productId).toList();
        Map<Long, Product> lockedProducts = productRepository.findAllByIdInForUpdate(productIds).stream()
                .collect(Collectors.toMap(Product::id, Function.identity()));

        List<CustomerOrder.OrderLine> orderLines = cartItems.stream()
                .map(item -> {
                    Product product = lockedProducts.get(item.productId());
                    if (product == null) {
                        throw new NotFoundException("Product not found: " + item.productId());
                    }
                    product.reduceStock(item.quantity());
                    BigDecimal discountedUnitPrice = pricingService.unitPrice(product, discountPercentage);
                    BigDecimal lineTotal = discountedUnitPrice.multiply(BigDecimal.valueOf(item.quantity()));
                    return new CustomerOrder.OrderLine(product.id(), product.name(), discountedUnitPrice,
                            item.quantity(), lineTotal);
                })
                .toList();

        CustomerOrder savedOrder = orderRepository.save(new CustomerOrder.Builder()
                .user(user)
                .items(orderLines)
                .status("PLACED")
                .build());
        cartRepository.deleteByUserId(userId);
        return savedOrder;
    }

    public List<CustomerOrder> history(Long userId) {
        userService.get(userId);
        return orderRepository.findByUserIdOrderByCreatedAtDescIdDesc(userId);
    }
}
