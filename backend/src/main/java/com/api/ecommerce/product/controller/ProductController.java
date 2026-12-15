package com.api.ecommerce.product.controller;

import com.api.ecommerce.dto.ApiResponse;
import com.api.ecommerce.dto.PageResponseDto;
import com.api.ecommerce.product.dto.ProductRequest;
import com.api.ecommerce.product.dto.ProductResponse;
import com.api.ecommerce.product.dto.ProductUpdateRequest;
import com.api.ecommerce.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody ProductRequest productRequest) {
        ProductResponse response=productService.createProduct(productRequest);
        return ResponseEntity.ok(
                new ApiResponse<ProductResponse>(
                        true,
                        "Product Created",
                        response
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>>
    getProductById( @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Product fetched successfully",
                        productService.getProductById(id)
                )
        );
    }

    @GetMapping
    public ResponseEntity<
            ApiResponse<PageResponseDto<ProductResponse>>> getAllProducts(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name="sortBy", defaultValue = "id") String sortBy,
            @RequestParam(name="direction",defaultValue = "asc") String direction
    ){

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Products fetched successfully",
                        productService.getAllProducts(page, size, sortBy, direction)
                )
        );
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponseDto<ProductResponse>>> searchProducts(
            @RequestParam(name="keyword") String keyword,
            @RequestParam(name="page", defaultValue = "0") int page,
            @RequestParam(name="size", defaultValue = "10") int size,
            @RequestParam(name="sortBy", defaultValue = "id") String sortBy,
            @RequestParam(name="direction", defaultValue= "asc") String direction
    ){
        var products =
                productService.searchProducts(
                        keyword,
                        page,
                        size,
                        sortBy,
                        direction);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Products fetched successfully",
                        products
                )
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>>
    updateProduct(
            @PathVariable("id") Long id,
            @RequestBody @Valid ProductRequest request) {

        ProductResponse response =
                productService.updateProduct(
                        id,
                        request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Product updated successfully",
                        response
                )
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>>
    deleteProduct(
            @PathVariable("id") Long id) {

        productService.deleteProduct(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Product deleted successfully",
                        null
                )
        );
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<
            ApiResponse<PageResponseDto<ProductResponse>>>
    getProductsByCategory(
            @PathVariable("categoryId") Long categoryId,

            @RequestParam(name="page",defaultValue = "0")
            int page,

            @RequestParam(name="size",defaultValue = "10")
            int size) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Products fetched successfully",
                        productService
                                .getProductsByCategory(
                                        categoryId,
                                        page,
                                        size)
                )
        );
    }
}
