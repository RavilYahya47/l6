package com.course.lesson6.catalog.service;

import com.course.lesson6.catalog.exception.CategoryNotFoundException;
import com.course.lesson6.catalog.exception.DuplicateResourceException;
import com.course.lesson6.catalog.model.entity.Category;
import com.course.lesson6.catalog.model.enums.CategoryStatus;
import com.course.lesson6.catalog.model.request.CreateCategoryRequest;
import com.course.lesson6.catalog.model.response.CategoryResponse;
import com.course.lesson6.catalog.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional
    @CacheEvict(value = "categories", allEntries = true)
    public CategoryResponse createCategory(CreateCategoryRequest request) {
        log.info("Creating category with name: {}", request.getName());

        if (categoryRepository.existsByName(request.getName())) {
            log.warn("Category creation failed - name already exists: {}", request.getName());
            throw new DuplicateResourceException("Category with name '" + request.getName() + "' already exists");
        }

        Category category = Category.builder()
            .name(request.getName())
            .description(request.getDescription())
            .status(request.getStatus() != null ? request.getStatus() : CategoryStatus.ACTIVE)
            .build();

        Category saved = categoryRepository.save(category);
        log.info("Category created successfully with ID: {}", saved.getId());

        return CategoryResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "categories", key = "#id")
    public CategoryResponse getCategoryById(Long id) {
        log.debug("Fetching category with ID: {}", id);
        return categoryRepository.findById(id)
            .map(CategoryResponse::fromEntity)
            .orElseThrow(() -> {
                log.warn("Category not found with ID: {}", id);
                return new CategoryNotFoundException("Category not found with ID: " + id);
            });
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        log.debug("Fetching all categories");
        return categoryRepository.findAll().stream()
            .map(CategoryResponse::fromEntity)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getActiveCategories() {
        log.debug("Fetching active categories");
        return categoryRepository.findByStatus(CategoryStatus.ACTIVE).stream()
            .map(CategoryResponse::fromEntity)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Category getCategoryEntityById(Long id) {
        return categoryRepository.findById(id)
            .orElseThrow(() -> new CategoryNotFoundException("Category not found with ID: " + id));
    }

    @Transactional
    @CacheEvict(value = "categories", key = "#id")
    public void deleteCategory(Long id) {
        log.info("Deleting category with ID: {}", id);
        Category category = getCategoryEntityById(id);
        categoryRepository.delete(category);
        log.info("Category deleted successfully with ID: {}", id);
    }
}
