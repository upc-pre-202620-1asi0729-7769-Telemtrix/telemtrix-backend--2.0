package com.acme.motus.shared.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * Generic page of results (zero-based page index).
 */
@Schema(description = "A page of results")
public record PageResource<T>(
        @Schema(description = "Items of the current page")
        List<T> content,

        @Schema(description = "Zero-based page index", example = "0")
        int page,

        @Schema(description = "Requested page size", example = "20")
        int size,

        @Schema(description = "Total number of items", example = "135")
        long totalElements,

        @Schema(description = "Total number of pages", example = "7")
        int totalPages) {

    public static <T> PageResource<T> of(List<T> content, int page, int size, long totalElements) {
        int totalPages = size <= 0 ? 0 : (int) Math.ceil((double) totalElements / size);
        return new PageResource<>(content, page, size, totalElements, totalPages);
    }
}
