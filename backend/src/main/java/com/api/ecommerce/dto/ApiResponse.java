package com.api.ecommerce.dto;

public record ApiResponse <T>(
        boolean success,
        String message,
        T data
) {
}
