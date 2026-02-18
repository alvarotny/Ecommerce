package com.ecommerce.platform.shared.domain.valueobject;

import java.util.List;

public record PageResult<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean last
) {

    public PageResult {
        content = content != null ? List.copyOf(content) : List.of();
    }

    public static <T> PageResult<T> of(List<T> content, int page, int size,
                                        long totalElements, int totalPages, boolean last) {
        return new PageResult<>(content, page, size, totalElements, totalPages, last);
    }

    public static <T> PageResult<T> empty(int page, int size) {
        return new PageResult<>(List.of(), page, size, 0L, 0, true);
    }
}
