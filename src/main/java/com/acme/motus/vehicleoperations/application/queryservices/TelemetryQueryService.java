package com.acme.motus.vehicleoperations.application.queryservices;

import com.acme.motus.vehicleoperations.domain.model.aggregates.Telemetry;
import com.acme.motus.vehicleoperations.domain.model.queries.GetLatestTelemetryQuery;
import com.acme.motus.vehicleoperations.domain.model.queries.GetTelemetryByVehicleIdQuery;

import java.util.List;
import java.util.Optional;

/**
 * Read-side use cases for telemetry.
 */
public interface TelemetryQueryService {

    /**
     * One page of readings of a vehicle, newest first.
     */
    List<Telemetry> handle(GetTelemetryByVehicleIdQuery query);

    /**
     * Most recent reading of a vehicle.
     */
    Optional<Telemetry> handle(GetLatestTelemetryQuery query);

    /**
     * Total number of readings of a vehicle (used to build pages).
     */
    long countByVehicleId(Long vehicleId);
}
