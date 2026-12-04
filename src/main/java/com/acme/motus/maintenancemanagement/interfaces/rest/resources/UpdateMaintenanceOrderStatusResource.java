package com.acme.motus.maintenancemanagement.interfaces.rest.resources;

import com.acme.motus.maintenancemanagement.domain.model.valueobjects.MaintenanceStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Target status for a maintenance order")
public record UpdateMaintenanceOrderStatusResource(
        @Schema(description = "New status", example = "COMPLETED")
        @NotNull(message = "{validation.required}")
        MaintenanceStatus status) {
}
