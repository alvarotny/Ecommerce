package com.ecommerce.platform.shared.infrastructure.web;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success,
        T data,
        ApiError error,
        LocalDateTime timestamp
) {

    public record ApiError(
            String code,
            String message,
            List<String> details
    ) {
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, data, null, LocalDateTime.now());
    }

    public static <T> ApiResponse<T> error(String code, String message) {
        ApiError apiError = new ApiError(code, message, null);
        return new ApiResponse<>(false, null, apiError, LocalDateTime.now());
    }

    public static <T> ApiResponse<T> error(String code, String message, List<String> details) {
        ApiError apiError = new ApiError(code, message, details);
        return new ApiResponse<>(false, null, apiError, LocalDateTime.now());
    }
}
