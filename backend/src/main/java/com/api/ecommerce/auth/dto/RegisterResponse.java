package com.api.ecommerce.auth.dto;

public record RegisterResponse(
        boolean success,
        String message
) {
}
