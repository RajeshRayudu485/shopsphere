package com.shopsphere_common_dtos.product_service;

import java.math.BigDecimal;
import java.util.List;

public class CreateProductRequest {

	private String name;

	private String description;

	private BigDecimal price;

	private Integer stockQuantity;

	private Boolean active;

	private CategoryRequest category;

	private List<ImageRequest> images;

	public CreateProductRequest() {
	}

	// ============================================================
	// NAME
	// ============================================================

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	// ============================================================
	// DESCRIPTION
	// ============================================================

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	// ============================================================
	// PRICE
	// ============================================================

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	// ============================================================
	// STOCK QUANTITY
	// ============================================================

	public Integer getStockQuantity() {
		return stockQuantity;
	}

	public void setStockQuantity(Integer stockQuantity) {
		this.stockQuantity = stockQuantity;
	}

	// ============================================================
	// ACTIVE
	// ============================================================

	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	// ============================================================
	// CATEGORY
	// ============================================================

	public CategoryRequest getCategory() {
		return category;
	}

	public void setCategory(CategoryRequest category) {
		this.category = category;
	}

	// ============================================================
	// IMAGES
	// ============================================================

	public List<ImageRequest> getImages() {
		return images;
	}

	public void setImages(List<ImageRequest> images) {
		this.images = images;
	}
}