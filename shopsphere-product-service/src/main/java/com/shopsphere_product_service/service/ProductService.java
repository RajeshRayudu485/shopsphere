package com.shopsphere_product_service.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.shopsphere_common_dtos.product_service.CreateProductRequest;
import com.shopsphere_common_dtos.product_service.ProductResponse;

public interface ProductService {

	void deleteProduct(Long id);

	ProductResponse createProduct(CreateProductRequest request, List<MultipartFile> images);

}
