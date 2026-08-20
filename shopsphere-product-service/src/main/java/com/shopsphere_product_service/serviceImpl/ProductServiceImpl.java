package com.shopsphere_product_service.serviceImpl;

import java.util.Comparator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.shopsphere_common_dtos.product_service.CreateProductRequest;
import com.shopsphere_common_dtos.product_service.ProductResponse;
import com.shopsphere_product_service.entity.Category;
import com.shopsphere_product_service.entity.Product;
import com.shopsphere_product_service.entity.ProductImage;
import com.shopsphere_product_service.helper.CloudinaryHelper;
import com.shopsphere_product_service.repository.CategoryRepository;
import com.shopsphere_product_service.repository.ProductRepository;
import com.shopsphere_product_service.service.ProductService;

import jakarta.transaction.Transactional;

@Service
public class ProductServiceImpl implements ProductService {

	private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);

	private final ProductRepository productRepository;
	private final CategoryRepository categoryRepository;
	private final CloudinaryHelper imageService;

	public ProductServiceImpl(ProductRepository productRepository, CategoryRepository categoryRepository,
			CloudinaryHelper imageService) {

		this.productRepository = productRepository;
		this.categoryRepository = categoryRepository;
		this.imageService = imageService;
	}

	// ============================================================
	// CREATE PRODUCT
	// ===========================================================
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

	@Override
	@Transactional
	public ProductResponse createProduct(CreateProductRequest request, List<MultipartFile> images) {

		log.info("Creating product. name={}, categoryId={}", request.getName(), request.getCategory());

		// ============================================================
		// FIND CATEGORY
		// ============================================================

		Category category = categoryRepository.findByCategory(request.getCategory())
				.orElseThrow(() -> new RuntimeException("Category not found with id: " + request.getCategory()));

		log.info("Category found. id={}, name={}", category.getId(), category.getName());

		// ============================================================
		// CREATE PRODUCT
		// ============================================================

		Product product = new Product();

		product.setName(request.getName());
		product.setDescription(request.getDescription());
		product.setPrice(request.getPrice());
		product.setStockQuantity(request.getStockQuantity());
		product.setActive(true);
		product.setCategory(category);

		// ============================================================
		// SAVE PRODUCT
		// ============================================================

		Product savedProduct = productRepository.save(product);

		log.info("Product saved. productId={}", savedProduct.getId());

		// ============================================================
		// UPLOAD PRODUCT IMAGES
		// ============================================================

		if (images != null && !images.isEmpty()) {

			int sortOrder = 0;

			for (MultipartFile image : images) {

				if (image == null || image.isEmpty()) {
					continue;
				}

				log.info("Uploading product image. productId={}, filename={}", savedProduct.getId(),
						image.getOriginalFilename());

				String imageUrl = imageService.saveImage(image);

				log.info("Image uploaded successfully. productId={}", savedProduct.getId());

				// ====================================================
				// CREATE PRODUCT IMAGE
				// ====================================================

				ProductImage productImage = new ProductImage();

				productImage.setImageUrl(imageUrl);

				// First valid image is primary
				productImage.setPrimaryImage(sortOrder == 0);

				productImage.setSortOrder(sortOrder);

				// Link image to product
				productImage.setProduct(savedProduct);

				// Add image to product
				savedProduct.getImages().add(productImage);

				sortOrder++;
			}
		}

		// ============================================================
		// SAVE PRODUCT + IMAGES
		// ============================================================

		savedProduct = productRepository.save(savedProduct);

		log.info("Product and images saved successfully. productId={}, imageCount={}", savedProduct.getId(),
				savedProduct.getImages().size());

		// ============================================================
		// BUILD RESPONSE
		// ============================================================

		ProductResponse response = new ProductResponse();

		response.setId(savedProduct.getId());
		response.setName(savedProduct.getName());
		response.setDescription(savedProduct.getDescription());
		response.setPrice(savedProduct.getPrice());
		response.setStockQuantity(savedProduct.getStockQuantity());
		response.setActive(savedProduct.getActive());

		// ============================================================
		// CATEGORY
		// ============================================================

		response.setCategoryId(category.getId());

		response.setCategoryName(category.getName());

		// ============================================================
		// IMAGE URLS
		// ============================================================

		List<String> imageUrls = savedProduct.getImages().stream()
				.sorted(Comparator.comparing(ProductImage::getSortOrder)).map(ProductImage::getImageUrl).toList();

		response.setImageUrls(imageUrls);

		// ============================================================
		// TIMESTAMPS
		// ============================================================

		response.setCreatedAt(savedProduct.getCreatedAt());

		response.setUpdatedAt(savedProduct.getUpdatedAt());

		return response;
	}
}