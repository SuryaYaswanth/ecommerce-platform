package com.api.ecommerce.dto;

import java.util.List;

public record PageResponseDto<T>(
        List<T> content,
        int page,
        int size,
        Long total,
        int totalPages,
        boolean first,
        boolean last
) {
}
