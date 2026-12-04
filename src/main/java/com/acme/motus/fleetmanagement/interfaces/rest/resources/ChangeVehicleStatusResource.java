package com.acme.motus.fleetmanagement.interfaces.rest.resources;

import com.acme.motus.fleetmanagement.domain.model.valueobjects.VehicleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Target status for a vehicle")
public record ChangeVehicleStatusResource(
        @Schema(description = "New status", example = "IN_MAINTENANCE")
        @NotNull(message = "{validation.required}")
        VehicleStatus status) {
}
