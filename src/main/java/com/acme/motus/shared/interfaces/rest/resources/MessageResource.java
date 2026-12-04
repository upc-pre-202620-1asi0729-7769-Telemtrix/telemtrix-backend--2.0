package com.acme.motus.shared.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Generic response body carrying a single message (for example after a delete).
 */
@Schema(description = "Generic message response")
public record MessageResource(
        @Schema(description = "Human readable message", example = "Operation completed successfully")
        String message) {
}
