package com.acme.motus.inspectionmanagement.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(description = "An inspection of a vehicle")
public record InspectionResource(
        @Schema(description = "Inspection id", example = "1")
        Long id,

        @Schema(description = "Vehicle id", example = "1")
        Long vehicleId,

        @Schema(description = "Inspector id", example = "1")
        Long inspectorId,

        @Schema(description = "Moment of the inspection (UTC)", example = "2023-10-27T07:30:00Z")
        Instant date,

        @Schema(description = "Checked elements")
        List<InspectionItemResource> items,

        @Schema(description = "Free-text observations", nullable = true)
        String observations,

        @Schema(description = "True when at least one element failed", example = "false")
        boolean hasFailures) {
}
