package com.api.ecommerce.category.dto;

public record CategoryUpdateRequest(
        String name,
        String description
) {
}
