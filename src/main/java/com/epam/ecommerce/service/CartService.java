package com.epam.ecommerce.service;

import com.epam.ecommerce.dto.AddToCartRequest;
import com.epam.ecommerce.dto.CartSummaryResponse;
import com.epam.ecommerce.exception.ConflictException;
import com.epam.ecommerce.exception.NotFoundException;
import com.epam.ecommerce.model.CartItem;
import com.epam.ecommerce.model.Product;
import com.epam.ecommerce.model.UserAccount;
import com.epam.ecommerce.repository.CartRepository;
import com.epam.ecommerce.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CartService {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserService userService;
    private final ProductPricingService pricingService;

    public CartService(CartRepository cartRepository,
                       ProductRepository productRepository,
                       UserService userService,
                       ProductPricingService pricingService) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.userService = userService;
        this.pricingService = pricingService;
    }

    @Transactional
    public CartItem add(Long userId, AddToCartRequest request) {
        UserAccount user = userService.get(userId);
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new NotFoundException("Product not found: " + request.productId()));

        CartItem item = cartRepository.findByUserIdAndProductId(userId, product.id()).orElse(null);
        int previousQuantity = item == null ? 0 : item.quantity();

        if (request.quantity() > product.stock() - previousQuantity) {
            throw new ConflictException("Requested quantity exceeds available stock");
        }

        if (item == null) {
            return cartRepository.save(new CartItem(user, product, request.quantity()));
        }
        item.setQuantity(previousQuantity + request.quantity());
        return cartRepository.save(item);
    }

    public List<CartItem> view(Long userId) {
        userService.get(userId);
        return cartRepository.findByUserIdOrderByProductIdAsc(userId);
    }

    @Transactional
    public void remove(Long userId, Long productId) {
        userService.get(userId);
        cartRepository.deleteByUserIdAndProductId(userId, productId);
    }

    public BigDecimal total(Long userId) {
        return total(userId, BigDecimal.ZERO);
    }

    public BigDecimal total(Long userId, BigDecimal discountPercentage) {
        return priceCart(userId, discountPercentage).stream()
                .map(PricedCartLine::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public CartSummaryResponse summary(Long userId, BigDecimal discountPercentage) {
        List<PricedCartLine> lines = priceCart(userId, discountPercentage);
        StringBuilder summary = new StringBuilder();
        BigDecimal total = BigDecimal.ZERO;

        if (lines.isEmpty()) {
            summary.append("Your cart is empty.");
        } else {
            for (PricedCartLine line : lines) {
                summary.append(line.productName())
                        .append(" x ").append(line.quantity())
                        .append(" @ ").append(line.unitPrice())
                        .append(" = ").append(line.lineTotal())
                        .append(System.lineSeparator());
                total = total.add(line.lineTotal());
            }
            summary.append("Total: ").append(total);
        }
        return new CartSummaryResponse(summary.toString(), total);
    }

    private List<PricedCartLine> priceCart(Long userId, BigDecimal discountPercentage) {
        return view(userId).stream()
                .map(item -> {
                    Product product = item.product();
                    BigDecimal unitPrice = pricingService.unitPrice(product, discountPercentage);
                    BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.quantity()));
                    return new PricedCartLine(product.name(), item.quantity(), unitPrice, lineTotal);
                })
                .toList();
    }

    private record PricedCartLine(String productName, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {}
}
