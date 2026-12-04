package com.acme.motus.vehicleoperations.domain.model.queries;

/**
 * Most recent telemetry reading of a vehicle.
 */
public record GetLatestTelemetryQuery(Long vehicleId) {

    public GetLatestTelemetryQuery {
        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle id must be a positive number");
        }
    }
}
