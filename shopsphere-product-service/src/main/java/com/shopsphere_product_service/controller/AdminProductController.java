package com.shopsphere_product_service.controller;

import com.shopsphere_common_dtos.product_service.CreateProductRequest;
import com.shopsphere_common_dtos.product_service.ProductResponse;
import com.shopsphere_product_service.service.ProductService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/products")
public class AdminProductController {

    private static final Logger log =
            LoggerFactory.getLogger(AdminProductController.class);

    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    // ============================================================
    // CREATE PRODUCT
    // ============================================================

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @RequestBody CreateProductRequest request) {

        log.info("========================================");
        log.info("ADMIN CREATE PRODUCT API HIT");

        log.info(
                "Create product request received. name={}, price={}, stockQuantity={}, categoryId={}",
                request.getName(),
                request.getPrice(),
                request.getStockQuantity(),
                request.getCategoryId()
        );

        ProductResponse response =
                productService.createProduct(request);

        log.info(
                "Product created successfully. productId={}, name={}",
                response.getId(),
                response.getName()
        );

        log.info("ADMIN CREATE PRODUCT API COMPLETED");

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // ============================================================
    // UPDATE PRODUCT
    // ============================================================

//    @PutMapping("/{id}")
//    public ResponseEntity<ProductResponse> updateProduct(
//            @PathVariable Long id,
//            @RequestBody UpdateProductRequest request) {
//
//        log.info("========================================");
//        log.info("ADMIN UPDATE PRODUCT API HIT");
//        log.info("Updating product. productId={}", id);
//
//        log.info(
//                "Update product request received. productId={}, name={}, price={}, stockQuantity={}",
//                id,
//                request.getName(),
//                request.getPrice(),
//                request.getStockQuantity()
//        );
//
//        ProductResponse response =
//                productService.updateProduct(id, request);
//
//        log.info(
//                "Product updated successfully. productId={}",
//                response.getId()
//        );
//
//        log.info("ADMIN UPDATE PRODUCT API COMPLETED");
//
//        return ResponseEntity.ok(response);
//    }
//
//    // ============================================================
//    // UPDATE QUANTITY
//    // ============================================================
//
//    @PatchMapping("/{id}/quantity")
//    public ResponseEntity<ProductResponse> updateQuantity(
//            @PathVariable Long id,
//            @RequestBody UpdateQuantityRequest request) {
//
//        log.info("========================================");
//        log.info("ADMIN UPDATE PRODUCT QUANTITY API HIT");
//
//        log.info(
//                "Updating product quantity. productId={}, newQuantity={}",
//                id,
//                request.getQuantity()
//        );
//
//        ProductResponse response =
//                productService.updateQuantity(id, request);
//
//        log.info(
//                "Product quantity updated successfully. productId={}, quantity={}",
//                response.getId(),
//                response.getStockQuantity()
//        );
//
//        log.info("ADMIN UPDATE PRODUCT QUANTITY API COMPLETED");
//
//        return ResponseEntity.ok(response);
//    }

    // ============================================================
    // DELETE PRODUCT
    // ============================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id) {

        log.info("========================================");
        log.info("ADMIN DELETE PRODUCT API HIT");

        log.info(
                "Deleting product. productId={}",
                id
        );

        productService.deleteProduct(id);

        log.info(
                "Product deleted successfully. productId={}",
                id
        );

        log.info("ADMIN DELETE PRODUCT API COMPLETED");

        return ResponseEntity.noContent().build();
    }
}