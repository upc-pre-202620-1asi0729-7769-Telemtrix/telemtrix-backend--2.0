package com.acme.motus.fleetmanagement.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "A vehicle of the fleet")
public record VehicleResource(
        @Schema(description = "Vehicle id", example = "1")
        Long id,

        @Schema(description = "License plate", example = "ABC-123")
        String plate,

        @Schema(description = "Brand", example = "Toyota")
        String brand,

        @Schema(description = "Model", example = "Hiace")
        String model,

        @Schema(description = "Manufacturing year", example = "2020")
        int year,

        @Schema(description = "Odometer reading in kilometers", example = "45000")
        int odometer,

        @Schema(description = "Status", example = "AVAILABLE", allowableValues = {"AVAILABLE", "IN_MAINTENANCE", "OUT_OF_SERVICE"})
        String status) {
}
