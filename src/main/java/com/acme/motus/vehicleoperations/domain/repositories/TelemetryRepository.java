package com.acme.motus.vehicleoperations.domain.repositories;

import com.acme.motus.vehicleoperations.domain.model.aggregates.Telemetry;

import java.util.List;
import java.util.Optional;

/**
 * Domain port for telemetry persistence. Implemented by a JPA adapter in the infrastructure layer.
 */
public interface TelemetryRepository {

    Telemetry save(Telemetry telemetry);

    Optional<Telemetry> findById(Long id);

    /**
     * All readings, newest first.
     */
    List<Telemetry> findAll();

    /**
     * Every reading of a vehicle, newest first.
     */
    List<Telemetry> findByVehicleId(Long vehicleId);

    /**
     * One page of readings of a vehicle, newest first (zero-based page index).
     */
    List<Telemetry> findByVehicleId(Long vehicleId, int page, int size);

    long countByVehicleId(Long vehicleId);

    Optional<Telemetry> findLatestByVehicleId(Long vehicleId);
}
