package com.course.lesson6.catalog.repository;

import com.course.lesson6.catalog.model.entity.Category;
import com.course.lesson6.catalog.model.enums.CategoryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByName(String name);

    boolean existsByName(String name);

    List<Category> findByStatus(CategoryStatus status);
}
