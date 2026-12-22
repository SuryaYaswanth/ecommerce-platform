package com.api.ecommerce.order.dto;

import jakarta.validation.constraints.NotNull;

public record CheckoutRequest(
        @NotNull
        Long addressId
) {
}
