package com.shopsphere_product_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopsphere_common_dtos.product_service.CategoryRequest;
import com.shopsphere_product_service.entity.Category;
import com.shopsphere_product_service.entity.Product;

public interface CategoryRepository extends JpaRepository<Category, Long> {

	Optional<Category> findByName(String name);

	Optional<Category> findByCategory(CategoryRequest category);
}
