package com.acme.motus.inspectionmanagement.interfaces.rest.resources;

import com.acme.motus.inspectionmanagement.domain.model.valueobjects.CheckStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "A checked element of an inspection")
public record InspectionItemResource(
        @Schema(description = "Element name", example = "Frenos")
        @NotBlank(message = "{validation.required}")
        @Size(max = 100, message = "{validation.size}")
        String name,

        @Schema(description = "Result of the check", example = "OK", allowableValues = {"OK", "FAIL"})
        @NotNull(message = "{validation.required}")
        CheckStatus status) {
}
