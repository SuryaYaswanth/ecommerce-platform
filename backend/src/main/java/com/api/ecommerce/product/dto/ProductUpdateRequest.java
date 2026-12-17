package com.api.ecommerce.product.dto;

import java.math.BigDecimal;

public record ProductUpdateRequest(
        String name,
        String description,
        BigDecimal price,
        Integer stockQuantity,
        Long categoryId
) {
}
