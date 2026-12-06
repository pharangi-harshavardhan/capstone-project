package com.epam.ecommerce.repository;

import com.epam.ecommerce.model.CartItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CartRepository extends JpaRepository<CartItem, Long> {
    @EntityGraph(attributePaths = {"product", "user"})
    List<CartItem> findByUserIdOrderByProductIdAsc(Long userId);

    Optional<CartItem> findByUserIdAndProductId(Long userId, Long productId);

    void deleteByUserIdAndProductId(Long userId, Long productId);

    void deleteByUserId(Long userId);

    void deleteByProductId(Long productId);
}
