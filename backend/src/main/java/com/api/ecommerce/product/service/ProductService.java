package com.api.ecommerce.product.service;

import com.api.ecommerce.category.entity.Category;
import com.api.ecommerce.category.repository.CategoryRepository;
import com.api.ecommerce.common.exception.ResourceNotFoundException;
import com.api.ecommerce.dto.PageResponseDto;
import com.api.ecommerce.product.dto.ProductRequest;
import com.api.ecommerce.product.dto.ProductResponse;
import com.api.ecommerce.product.entity.Product;
import com.api.ecommerce.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductResponse createProduct(ProductRequest productRequest) {
        Category category = categoryRepository.findById(productRequest.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Product product = Product.builder()
                .name(productRequest.name())
                .description(productRequest.description())
                .price(productRequest.price())
                .stockQuantity(productRequest.stockQuantity())
                .category(category)
                .build();
        Product savedProduct = productRepository.save(product);

        return mapToResponse(savedProduct);
    }


    public ProductResponse getProductById(Long id) {

        Product product = getProductByIdOrThrow(id);
        return mapToResponse(product);
    }

    public PageResponseDto<ProductResponse> getAllProducts(int page, int size,String sortBy, String direction) {
        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<ProductResponse>responsePage =  productRepository.findAll(pageable)
                .map(this::mapToResponse);
        return mapToPageResponse(responsePage);
    }

    public PageResponseDto<ProductResponse> searchProducts(
            String keyword,
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable =
                PageRequest.of(page, size, sort);

        Page<ProductResponse> response =  productRepository
                .findByNameContainingIgnoreCase(
                        keyword,
                        pageable)
                .map(this::mapToResponse);
        return mapToPageResponse(response);
    }

    @Transactional
    public ProductResponse updateProduct(
            Long productId,
            ProductRequest request) {

        Product product = getProductByIdOrThrow(productId);

        Category category = categoryRepository
                .findById(request.categoryId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Category not found"));

        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setCategory(category);

        Product updated = productRepository.save(product);

        return mapToResponse(updated);
    }

    @Transactional
    public void deleteProduct(Long productId) {

        Product product = getProductByIdOrThrow(productId);
        productRepository.delete(product);
    }

    public PageResponseDto<ProductResponse> getProductsByCategory(
            Long categoryId,
            int page,
            int size) {

        Pageable pageable =
                PageRequest.of(page, size);

        Page<ProductResponse> response =  productRepository
                .findByCategoryId(
                        categoryId,
                        pageable)
                .map(this::mapToResponse);

        return mapToPageResponse(response);
    }

    private ProductResponse mapToResponse(Product product) {
        return new ProductResponse(product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getCategory().getName()
        );

    }

    private PageResponseDto<ProductResponse> mapToPageResponse(Page<ProductResponse> page){
        return new PageResponseDto<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }

    private Product getProductByIdOrThrow(Long productId){
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("ProductNor found"));
    }
}
