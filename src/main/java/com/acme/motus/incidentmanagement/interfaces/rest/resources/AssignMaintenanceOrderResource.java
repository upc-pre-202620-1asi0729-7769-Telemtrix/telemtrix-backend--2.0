package com.acme.motus.incidentmanagement.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Links a maintenance order to an incident")
public record AssignMaintenanceOrderResource(
        @Schema(description = "Maintenance order id", example = "3")
        @NotNull @Positive
        Long maintenanceOrderId) {
}
