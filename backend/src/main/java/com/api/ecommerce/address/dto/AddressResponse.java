package com.api.ecommerce.address.dto;

public record AddressResponse(
        Long id,
        String fullName,
        String phoneNumber,
        String addressLine1,
        String addressLine2,
        String city,
        String state,
        String postalCode,
        String country
) {
}
