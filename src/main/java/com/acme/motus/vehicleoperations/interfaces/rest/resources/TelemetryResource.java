package com.acme.motus.vehicleoperations.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "A telemetry reading")
public record TelemetryResource(
        @Schema(description = "Reading id", example = "1")
        Long id,

        @Schema(description = "Vehicle id", example = "1")
        Long vehicleId,

        @Schema(description = "Moment of the reading (UTC)", example = "2023-10-27T12:00:00Z")
        Instant timestamp,

        @Schema(description = "Latitude", example = "-12.0464")
        double latitude,

        @Schema(description = "Longitude", example = "-77.0428")
        double longitude,

        @Schema(description = "Speed in km/h", example = "60")
        double speed,

        @Schema(description = "Fuel level in percent", example = "75")
        double fuelLevel,

        @Schema(description = "Engine temperature in degrees Celsius", example = "90")
        double engineTemperature) {
}
