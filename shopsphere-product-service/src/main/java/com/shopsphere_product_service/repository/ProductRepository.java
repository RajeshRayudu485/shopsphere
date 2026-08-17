package com.shopsphere_product_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopsphere_product_service.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}