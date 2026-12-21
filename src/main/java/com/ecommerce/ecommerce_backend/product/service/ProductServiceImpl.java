package com.ecommerce.ecommerce_backend.product.service;

import com.ecommerce.ecommerce_backend.common.exception.BusinessException;
import com.ecommerce.ecommerce_backend.common.exception.ResourceNotFoundException;
import com.ecommerce.ecommerce_backend.product.dto.ProductRequestDto;
import com.ecommerce.ecommerce_backend.product.dto.ProductResponseDto;
import com.ecommerce.ecommerce_backend.product.dto.ProductUpdateRequestDto;
import com.ecommerce.ecommerce_backend.product.entity.Product;
import com.ecommerce.ecommerce_backend.product.mapper.ProductMapper;
import com.ecommerce.ecommerce_backend.product.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {


    private final ProductRepository repo;
    private final ProductMapper mapper;

    public ProductServiceImpl(ProductRepository repo, ProductMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public ProductResponseDto createProduct(ProductRequestDto productRequestDto) {

        String normalizedSku = productRequestDto.getSku().trim().toLowerCase();

        if(repo.existsBySku(normalizedSku)) {
            throw new BusinessException("sku already exists");
        }

        Product product = mapper.toEntity(productRequestDto);
        product.setSku(normalizedSku);
        Product SavedProduct = repo.save(product);

        return mapper.toResponse(SavedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponseDto getProductById(Long id){

        Product product = repo.findByIdAndIsDeletedFalse(id).orElseThrow(() ->
                new ResourceNotFoundException("product not found"));

        return mapper.toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponseDto> getAllProducts(Pageable pageable) {

        Page<Product> productPage = repo.findAllByIsDeletedFalse(pageable);

        return productPage.map(mapper::toResponse);
    }

    @Override
    @Transactional
    public ProductResponseDto updateProduct(
            Long id,
            ProductUpdateRequestDto request
    ) {

        Product product = repo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found")
                );

        mapper.toUpdate(product, request);

        Product updatedProduct = repo.save(product);

        return mapper.toResponse(updatedProduct);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {

        Product product = repo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found")
                );

        product.setDeleted(true);
        repo.save(product);
    }
}
