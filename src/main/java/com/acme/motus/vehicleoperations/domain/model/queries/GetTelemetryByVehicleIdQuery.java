package com.acme.motus.vehicleoperations.domain.model.queries;

/**
 * Telemetry readings of a vehicle, newest first, paginated (zero-based page index).
 */
public record GetTelemetryByVehicleIdQuery(Long vehicleId, int page, int size) {

    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    public GetTelemetryByVehicleIdQuery {
        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle id must be a positive number");
        }
        if (page < 0) {
            throw new IllegalArgumentException("Page must be zero or greater");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new IllegalArgumentException("Size must be between 1 and " + MAX_SIZE);
        }
    }

    public GetTelemetryByVehicleIdQuery(Long vehicleId) {
        this(vehicleId, DEFAULT_PAGE, DEFAULT_SIZE);
    }
}
