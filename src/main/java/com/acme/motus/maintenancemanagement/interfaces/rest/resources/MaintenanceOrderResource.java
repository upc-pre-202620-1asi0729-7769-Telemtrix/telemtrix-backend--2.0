package com.acme.motus.maintenancemanagement.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "A maintenance order")
public record MaintenanceOrderResource(
        @Schema(description = "Order id", example = "1")
        Long id,

        @Schema(description = "Vehicle id", example = "3")
        Long vehicleId,

        @Schema(description = "Type", example = "PREVENTIVE", allowableValues = {"PREVENTIVE", "CORRECTIVE"})
        String type,

        @Schema(description = "Work description", example = "Cambio de pastillas de freno")
        String description,

        @Schema(description = "Scheduled moment (UTC)", example = "2023-10-29T10:00:00Z")
        Instant scheduledDate,

        @Schema(description = "Cost", example = "120.00")
        BigDecimal cost,

        @Schema(description = "Status", example = "PENDING", allowableValues = {"PENDING", "IN_PROGRESS", "COMPLETED"})
        String status) {
}
