package com.ecommerce.ecommerce_backend.product.controller;

import com.ecommerce.ecommerce_backend.common.response.ApiResponse;
import com.ecommerce.ecommerce_backend.product.dto.ProductRequestDto;
import com.ecommerce.ecommerce_backend.product.dto.ProductResponseDto;
import com.ecommerce.ecommerce_backend.product.dto.ProductUpdateRequestDto;
import com.ecommerce.ecommerce_backend.product.entity.Product;
import com.ecommerce.ecommerce_backend.product.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponseDto>>
    createProduct(@Valid @RequestBody ProductRequestDto productRequestDto) {

        ProductResponseDto response = service.createProduct(productRequestDto);

        ApiResponse<ProductResponseDto> apiResponse =
                ApiResponse.success("Product created successfully", response);

        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponseDto>> getProductByID(@PathVariable Long id){

        ProductResponseDto response = service.getProductById(id);

        ApiResponse<ProductResponseDto> apiResponse =
                ApiResponse.success("Product found successfully", response);

        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProductResponseDto>>>
    getAllProducts(@RequestParam(defaultValue = "0") int page,
                   @RequestParam(defaultValue = "10") int size,
                   @RequestParam(defaultValue = "createdAt") String sortBy,
                   @RequestParam(defaultValue = "desc") String direction){

        if(page < 0){
            throw new IllegalArgumentException("page is negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        Sort.Direction sortDirection =
                Sort.Direction.fromString(direction);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        Page<ProductResponseDto> products =
                service.getAllProducts(pageable);

        ApiResponse<Page<ProductResponseDto>> response =
                ApiResponse.success(
                        "Products retrieved successfully",
                        products
                );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponseDto>>
    updateProducts(@PathVariable Long id,
                   @Valid @RequestBody ProductUpdateRequestDto productUpdateRequestDto){
        ProductResponseDto updatedProduct =
                service.updateProduct(id, productUpdateRequestDto);

        ApiResponse<ProductResponseDto> response =
                ApiResponse.success(
                        "Product updated successfully",
                        updatedProduct
                );

        return ResponseEntity.ok(response);

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id){

        service.deleteProduct(id);

        ApiResponse<Void> response =
                ApiResponse.success("Product Deleted Successfully", null);

        return ResponseEntity.ok(response);

    }





}
