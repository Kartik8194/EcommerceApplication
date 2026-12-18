package com.ecommerce.ecommerce_backend.product.repository;

import com.ecommerce.ecommerce_backend.product.dto.ProductResponseDto;
import com.ecommerce.ecommerce_backend.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product,Long> {

    Optional<ProductResponseDto> findBySku(String sku);

    boolean existsBySku(String sku);

    Optional<Product> findByIdAndIsDeletedFalse(Long id);

    boolean existsBySkuAndIsDeletedFalse(String sku);

    Page<Product> findAllByIsDeletedFalse(Pageable pageable);
}
