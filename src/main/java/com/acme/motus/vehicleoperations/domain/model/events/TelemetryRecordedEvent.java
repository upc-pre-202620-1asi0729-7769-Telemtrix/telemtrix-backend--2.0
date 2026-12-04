package com.acme.motus.vehicleoperations.domain.model.events;

import java.time.Instant;

/**
 * Raised once a telemetry reading has been persisted.
 */
public record TelemetryRecordedEvent(
        Long telemetryId,
        Long vehicleId,
        Instant timestamp,
        double fuelLevel,
        double engineTemperature,
        Instant occurredOn) {
}
