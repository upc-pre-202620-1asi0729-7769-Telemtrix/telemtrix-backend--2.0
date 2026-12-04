package com.acme.motus.vehicleoperations.domain.model.commands;

import org.jspecify.annotations.Nullable;

import java.time.Instant;

/**
 * Records a telemetry reading. When timestamp is null the server time is used.
 */
public record RecordTelemetryCommand(
        Long vehicleId,
        @Nullable Instant timestamp,
        double latitude,
        double longitude,
        double speed,
        double fuelLevel,
        double engineTemperature) {

    public RecordTelemetryCommand {
        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle id must be a positive number");
        }
    }
}
