package com.acme.motus.vehicleoperations.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.Instant;

@Schema(description = "A telemetry reading sent by a vehicle")
public record RecordTelemetryResource(
        @Schema(description = "Vehicle id", example = "1")
        @NotNull(message = "{validation.required}")
        @Positive(message = "{validation.positive}")
        Long vehicleId,

        @Schema(description = "Moment of the reading (UTC). Defaults to the server time", example = "2023-10-27T12:00:00Z", nullable = true)
        Instant timestamp,

        @Schema(description = "Latitude", example = "-12.0464")
        @NotNull(message = "{validation.required}")
        @DecimalMin(value = "-90.0", message = "{validation.latitude.range}")
        @DecimalMax(value = "90.0", message = "{validation.latitude.range}")
        Double latitude,

        @Schema(description = "Longitude", example = "-77.0428")
        @NotNull(message = "{validation.required}")
        @DecimalMin(value = "-180.0", message = "{validation.longitude.range}")
        @DecimalMax(value = "180.0", message = "{validation.longitude.range}")
        Double longitude,

        @Schema(description = "Speed in km/h", example = "60")
        @NotNull(message = "{validation.required}")
        @PositiveOrZero(message = "{validation.positive.or.zero}")
        Double speed,

        @Schema(description = "Fuel level in percent (0-100)", example = "75")
        @NotNull(message = "{validation.required}")
        @DecimalMin(value = "0.0", message = "{validation.percentage.range}")
        @DecimalMax(value = "100.0", message = "{validation.percentage.range}")
        Double fuelLevel,

        @Schema(description = "Engine temperature in degrees Celsius (0-200)", example = "90")
        @NotNull(message = "{validation.required}")
        @DecimalMin(value = "0.0", message = "{validation.temperature.range}")
        @DecimalMax(value = "200.0", message = "{validation.temperature.range}")
        Double engineTemperature) {
}
