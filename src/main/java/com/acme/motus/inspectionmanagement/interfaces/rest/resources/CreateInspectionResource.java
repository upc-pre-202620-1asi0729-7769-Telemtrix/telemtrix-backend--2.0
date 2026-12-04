package com.acme.motus.inspectionmanagement.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

@Schema(description = "Data required to register an inspection")
public record CreateInspectionResource(
        @Schema(description = "Inspected vehicle", example = "1")
        @NotNull(message = "{validation.required}")
        @Positive(message = "{validation.positive}")
        Long vehicleId,

        @Schema(description = "Moment of the inspection (UTC). Defaults to the server time", example = "2023-10-27T07:30:00Z", nullable = true)
        Instant date,

        @Schema(description = "Checked elements (at least one, unique names)")
        @NotEmpty(message = "{validation.items.not_empty}")
        @Valid
        List<InspectionItemResource> items,

        @Schema(description = "Free-text observations", example = "Todo en orden", nullable = true)
        @Size(max = 1000, message = "{validation.size}")
        String observations,

        @Schema(description = "Inspector id. Ignored for drivers (their own id is taken from the JWT); optional for fleet managers, who default to themselves",
                example = "1", nullable = true)
        @Positive(message = "{validation.positive}")
        Long inspectorId) {
}
