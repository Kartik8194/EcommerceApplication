package com.ecommerce.ecommerce_backend.product.mapper;

import com.ecommerce.ecommerce_backend.product.dto.ProductRequestDto;
import com.ecommerce.ecommerce_backend.product.dto.ProductResponseDto;
import com.ecommerce.ecommerce_backend.product.dto.ProductUpdateRequestDto;
import com.ecommerce.ecommerce_backend.product.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    // DTO to Entity
    public Product toEntity(ProductRequestDto request) {

        Product product = new Product();

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setBrand(request.getBrand());
        product.setSku(request.getSku());
        product.setPrice(request.getPrice());

        return product;
    }

    // Entity to Response DTO
    public ProductResponseDto toResponse(Product product) {

        ProductResponseDto response = new ProductResponseDto();

        response.setId(product.getId());
        response.setName(product.getName());
        response.setDescription(product.getDescription());
        response.setBrand(product.getBrand());
        response.setSku(product.getSku());
        response.setPrice(product.getPrice());
        response.setStatus(product.getStatus());
        response.setCreatedAt(product.getCreatedAt());
        response.setUpdatedAt(product.getUpdatedAt());

        return response;
    }

    // Update existing Entity
    public void toUpdate(Product product, ProductUpdateRequestDto request) {

        product.setName(request.getName().trim());

        product.setDescription(request.getDescription());

        product.setBrand(
                request.getBrand() != null
                        ? request.getBrand().trim()
                        : null
        );

        product.setPrice(request.getPrice());
    }
}
