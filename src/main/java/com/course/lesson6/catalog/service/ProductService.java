package com.course.lesson6.catalog.service;

import com.course.lesson6.catalog.exception.DuplicateResourceException;
import com.course.lesson6.catalog.exception.ProductNotFoundException;
import com.course.lesson6.catalog.model.entity.Category;
import com.course.lesson6.catalog.model.entity.Product;
import com.course.lesson6.catalog.model.enums.ProductStatus;
import com.course.lesson6.catalog.model.request.CreateProductRequest;
import com.course.lesson6.catalog.model.request.UpdateProductRequest;
import com.course.lesson6.catalog.model.response.ProductResponse;
import com.course.lesson6.catalog.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse createProduct(CreateProductRequest request) {
        log.info("Creating product with SKU: {}", request.getSku());

        if (productRepository.existsBySku(request.getSku())) {
            log.warn("Product creation failed - SKU already exists: {}", request.getSku());
            throw new DuplicateResourceException("Product with SKU '" + request.getSku() + "' already exists");
        }

        Category category = categoryService.getCategoryEntityById(request.getCategoryId());

        Product product = Product.builder()
            .sku(request.getSku())
            .name(request.getName())
            .description(request.getDescription())
            .price(request.getPrice())
            .stockQuantity(request.getStockQuantity())
            .status(request.getStatus() != null ? request.getStatus() : ProductStatus.ACTIVE)
            .category(category)
            .build();

        Product saved = productRepository.save(product);
        log.info("Product created successfully with ID: {} and SKU: {}", saved.getId(), saved.getSku());

        return ProductResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "products", key = "#id")
    public ProductResponse getProductById(Long id) {
        log.debug("Fetching product with ID: {}", id);
        return productRepository.findById(id)
            .map(ProductResponse::fromEntity)
            .orElseThrow(() -> {
                log.warn("Product not found with ID: {}", id);
                return new ProductNotFoundException("Product not found with ID: " + id);
            });
    }

    @Transactional
    public ProductResponse getProductByIdAndIncrementView(Long id) {
        log.debug("Fetching product with ID and incrementing view count: {}", id);
        Product product = productRepository.findById(id)
            .orElseThrow(() -> {
                log.warn("Product not found with ID: {}", id);
                return new ProductNotFoundException("Product not found with ID: " + id);
            });

        productRepository.incrementViewCount(id);
        log.debug("View count incremented for product ID: {}", id);

        product.setViewCount(product.getViewCount() + 1);
        return ProductResponse.fromEntity(product);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        log.debug("Fetching all products with pagination");
        return productRepository.findAll(pageable)
            .map(ProductResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByStatus(ProductStatus status, Pageable pageable) {
        log.debug("Fetching products by status: {}", status);
        return productRepository.findByStatus(status, pageable)
            .map(ProductResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getAvailableProducts(Pageable pageable) {
        log.debug("Fetching available products");
        return productRepository.findAvailableProducts(ProductStatus.ACTIVE, pageable)
            .map(ProductResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(String keyword, Pageable pageable) {
        log.debug("Searching products with keyword: {}", keyword);
        return productRepository.searchProducts(keyword, pageable)
            .map(ProductResponse::fromEntity);
    }

    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public ProductResponse updateProduct(Long id, UpdateProductRequest request) {
        log.info("Updating product with ID: {}", id);

        Product product = productRepository.findById(id)
            .orElseThrow(() -> {
                log.warn("Product not found with ID: {}", id);
                return new ProductNotFoundException("Product not found with ID: " + id);
            });

        if (request.getName() != null) {
            product.setName(request.getName());
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }
        if (request.getPrice() != null) {
            product.setPrice(request.getPrice());
        }
        if (request.getStockQuantity() != null) {
            product.setStockQuantity(request.getStockQuantity());
        }
        if (request.getStatus() != null) {
            product.setStatus(request.getStatus());
        }
        if (request.getCategoryId() != null) {
            Category category = categoryService.getCategoryEntityById(request.getCategoryId());
            product.setCategory(category);
        }

        Product updated = productRepository.save(product);
        log.info("Product updated successfully with ID: {}", updated.getId());

        return ProductResponse.fromEntity(updated);
    }

    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public void deleteProduct(Long id) {
        log.info("Deleting product with ID: {}", id);

        Product product = productRepository.findById(id)
            .orElseThrow(() -> {
                log.warn("Product not found with ID: {}", id);
                return new ProductNotFoundException("Product not found with ID: " + id);
            });

        productRepository.delete(product);
        log.info("Product deleted successfully with ID: {}", id);
    }
}
