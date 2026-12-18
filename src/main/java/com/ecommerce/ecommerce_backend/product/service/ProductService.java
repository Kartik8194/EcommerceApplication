package com.ecommerce.ecommerce_backend.product.service;

import com.ecommerce.ecommerce_backend.product.dto.ProductRequestDto;
import com.ecommerce.ecommerce_backend.product.dto.ProductResponseDto;
import com.ecommerce.ecommerce_backend.product.dto.ProductUpdateRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {

    ProductResponseDto createProduct (ProductRequestDto productRequestDto);
    ProductResponseDto getProductById(Long id);

    Page<ProductResponseDto> getAllProducts(Pageable pageable);

    ProductResponseDto updateProduct(
            Long id,
            ProductUpdateRequestDto request
    );

    void deleteProduct(Long id);
}
