package com.mercadolivre.productcomparison.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.mercadolivre.productcomparison.exception.ApiException;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record ApiResponse<T>(T data, ApiMetadata meta, ApiError error) {

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record ApiMetadata(long page, long size, long totalFilteredItems, long totalItems, long totalPages) {}

    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record ApiError(int status, String message, Instant timestamp) {}

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(data, null, null);
    }

    public static <T> ApiResponse<List<T>> success(Page<T> dataPage) {
        var meta = new ApiMetadata(
                dataPage.page(), dataPage.size(), dataPage.totalFilteredItems(),
                dataPage.totalItems(), dataPage.totalPages()
        );
        return new ApiResponse<>(dataPage.elements(), meta, null);
    }

    public static <T> ApiResponse<T> error(int status, String message) {
        var error = new ApiError(status, message, Instant.now());
        return new ApiResponse<>(null, null, error);
    }

    public static <T> ApiResponse<T> error(ApiException exception) {
        var error = new ApiError(exception.getHttpStatus(), exception.getMessage(), Instant.now());
        return new ApiResponse<>(null, null, error);
    }
}
