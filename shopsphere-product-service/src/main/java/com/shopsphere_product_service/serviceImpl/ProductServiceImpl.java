package com.shopsphere_product_service.serviceImpl;

import java.util.Collections;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.shopsphere_common_dtos.product_service.CreateProductRequest;
import com.shopsphere_common_dtos.product_service.ProductResponse;
import com.shopsphere_product_service.entity.Category;
import com.shopsphere_product_service.entity.Product;
import com.shopsphere_product_service.repository.CategoryRepository;
import com.shopsphere_product_service.repository.ProductRepository;
import com.shopsphere_product_service.service.ProductService;

import jakarta.transaction.Transactional;

@Service
public class ProductServiceImpl implements ProductService {

	private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);

	private final ProductRepository productRepository;
	private final CategoryRepository categoryRepository;

	public ProductServiceImpl(ProductRepository productRepository, CategoryRepository categoryRepository) {

		this.productRepository = productRepository;
		this.categoryRepository = categoryRepository;
	}

	// ============================================================
	// CREATE PRODUCT
	// ============================================================

	@Override
	@Transactional
	public ProductResponse createProduct(CreateProductRequest request) {

		log.info("========================================");
		log.info("CREATE PRODUCT SERVICE STARTED");

		log.info("Creating product. name={}, price={}, stockQuantity={}, categoryId={}", request.getName(),
				request.getPrice(), request.getStockQuantity(), request.getCategoryId());

		// --------------------------------------------------------
		// Find category
		// --------------------------------------------------------

		log.info("Searching category. categoryId={}", request.getCategoryId());

		Category category = categoryRepository.findById(request.getCategoryId()).orElseThrow(() -> {

			log.error("Category not found. categoryId={}", request.getCategoryId());

			return new RuntimeException("Category not found with id: " + request.getCategoryId());
		});

		log.info("Category found. categoryId={}, categoryName={}", category.getId(), category.getName());

		// --------------------------------------------------------
		// Create Product Entity
		// --------------------------------------------------------

		Product product = new Product();

		product.setName(request.getName());
		product.setDescription(request.getDescription());
		product.setPrice(request.getPrice());
		product.setStockQuantity(request.getStockQuantity());
		product.setCategory(category);
		product.setActive(true);

		log.info("Product entity prepared. name={}", product.getName());

		// --------------------------------------------------------
		// Save Product
		// --------------------------------------------------------

		Product savedProduct = productRepository.save(product);

		log.info("Product saved successfully. productId={}", savedProduct.getId());

		// --------------------------------------------------------
		// Create Response
		// --------------------------------------------------------

		ProductResponse response = new ProductResponse();

		response.setId(savedProduct.getId());
		response.setName(savedProduct.getName());
		response.setDescription(savedProduct.getDescription());
		response.setPrice(savedProduct.getPrice());
		response.setStockQuantity(savedProduct.getStockQuantity());
		response.setActive(savedProduct.getActive());

		response.setCategoryId(savedProduct.getCategory().getId());

		response.setCategoryName(savedProduct.getCategory().getName());

		response.setImageUrls(Collections.emptyList());

		response.setCreatedAt(savedProduct.getCreatedAt());

		response.setUpdatedAt(savedProduct.getUpdatedAt());

		log.info("Product response prepared. productId={}", savedProduct.getId());

		log.info("CREATE PRODUCT SERVICE COMPLETED");
		log.info("========================================");

		return response;
	}

	// ============================================================
	// DELETE PRODUCT
	// ============================================================

	@Override
	public void deleteProduct(Long id) {

		log.info("========================================");
		log.info("DELETE PRODUCT SERVICE STARTED. productId={}", id);

		// --------------------------------------------------------
		// Check product exists
		// --------------------------------------------------------

		log.info("Checking product existence. productId={}", id);

		Product product = productRepository.findById(id).orElseThrow(() -> {

			log.error("Product not found. productId={}", id);

			return new RuntimeException("Product not found with id: " + id);
		});

		log.info("Product found. productId={}, name={}", product.getId(), product.getName());

		// --------------------------------------------------------
		// Delete product
		// --------------------------------------------------------

		productRepository.delete(product);

		log.info("Product deleted successfully. productId={}", id);

		log.info("DELETE PRODUCT SERVICE COMPLETED");
		log.info("========================================");
	}
}