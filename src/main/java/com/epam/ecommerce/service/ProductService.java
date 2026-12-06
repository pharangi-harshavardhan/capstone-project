package com.epam.ecommerce.service;

import com.epam.ecommerce.dto.PageResponse;
import com.epam.ecommerce.dto.ProductDetailsRequest;
import com.epam.ecommerce.exception.NotFoundException;
import com.epam.ecommerce.factory.ProductFactory;
import com.epam.ecommerce.model.Product;
import com.epam.ecommerce.repository.CartRepository;
import com.epam.ecommerce.repository.ProductRepository;
import com.epam.ecommerce.strategy.CategorySearchStrategy;
import com.epam.ecommerce.strategy.NameSearchStrategy;
import com.epam.ecommerce.strategy.PriceRangeSearchStrategy;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ProductService {
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final ProductFactory productFactory;
    private final NameSearchStrategy nameSearchStrategy;
    private final CategorySearchStrategy categorySearchStrategy;
    private final PriceRangeSearchStrategy priceRangeSearchStrategy;

    public ProductService(ProductRepository productRepository,
                          CartRepository cartRepository,
                          ProductFactory productFactory,
                          NameSearchStrategy nameSearchStrategy,
                          CategorySearchStrategy categorySearchStrategy,
                          PriceRangeSearchStrategy priceRangeSearchStrategy) {
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
        this.productFactory = productFactory;
        this.nameSearchStrategy = nameSearchStrategy;
        this.categorySearchStrategy = categorySearchStrategy;
        this.priceRangeSearchStrategy = priceRangeSearchStrategy;
    }

    @Transactional
    @CacheEvict(value = {"products", "categories"}, allEntries = true)
    public Product create(ProductDetailsRequest request) {
        return productRepository.save(productFactory.create(request));
    }

    public PageResponse<Product> findAll(int page, int size) {
        if (page < 0 || size < 1) {
            throw new IllegalArgumentException("Page must be zero or greater and size must be at least one");
        }
        Page<Product> result = productRepository.findAll(PageRequest.of(page, size, Sort.by("id").ascending()));
        return new PageResponse<>(result.getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    @Cacheable("categories")
    public Set<String> findAllCategories() {
        return productRepository.findAllCategories();
    }

    @Cacheable(value = "products", key = "#id")
    public Product get(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found: " + id));
    }

    @Transactional
    @CacheEvict(value = {"products", "categories"}, allEntries = true)
    public Product update(Long id, ProductDetailsRequest request) {
        Product existing = get(id);
        existing.updateDetails(request.name(), request.category(), request.description(),
                request.price(), request.stock());
        return productRepository.save(existing);
    }

    @Transactional
    @CacheEvict(value = {"products", "categories"}, allEntries = true)
    public void delete(Long id) {
        Product product = get(id);
        cartRepository.deleteByProductId(id);
        productRepository.delete(product);
    }

    public List<Product> searchByName(String name) {
        requireSearchTerm(name);
        return nameSearchStrategy.search(name.trim());
    }

    public List<Product> searchByCategory(String category) {
        requireSearchTerm(category);
        return categorySearchStrategy.search(category.trim());
    }

    public List<Product> searchByPrice(BigDecimal min, BigDecimal max) {
        return priceRangeSearchStrategy.search(min, max);
    }

    private void requireSearchTerm(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Search value must not be blank");
        }
    }
}
