package com.api.ecommerce.auth.dto;

public record LoginRequest(
        String email,
        String password
) {
}
