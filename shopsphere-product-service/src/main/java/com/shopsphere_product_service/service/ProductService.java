package com.shopsphere_product_service.service;

import com.shopsphere_common_dtos.product_service.CreateProductRequest;
import com.shopsphere_common_dtos.product_service.ProductResponse;

public interface ProductService {

	ProductResponse createProduct(CreateProductRequest request);

	void deleteProduct(Long id);

}
