package com.acme.motus.vehicleoperations.infrastructure.assemblers;

import com.acme.motus.vehicleoperations.domain.model.aggregates.Telemetry;
import com.acme.motus.vehicleoperations.infrastructure.entities.TelemetryPersistenceEntity;

/**
 * Maps between the Telemetry aggregate and its JPA entity.
 */
public final class TelemetryPersistenceAssembler {

    private TelemetryPersistenceAssembler() {
    }

    public static Telemetry toDomainFromPersistence(TelemetryPersistenceEntity entity) {
        return Telemetry.reconstitute(
                entity.getId(),
                entity.getVehicleId(),
                entity.getTimestamp(),
                entity.getLatitude(),
                entity.getLongitude(),
                entity.getSpeed(),
                entity.getFuelLevel(),
                entity.getEngineTemperature());
    }

    public static TelemetryPersistenceEntity toPersistenceFromDomain(Telemetry telemetry) {
        TelemetryPersistenceEntity entity = new TelemetryPersistenceEntity();
        entity.setVehicleId(telemetry.getVehicleId());
        entity.setTimestamp(telemetry.getTimestamp());
        entity.setLatitude(telemetry.getLatitude());
        entity.setLongitude(telemetry.getLongitude());
        entity.setSpeed(telemetry.getSpeed());
        entity.setFuelLevel(telemetry.getFuelLevel());
        entity.setEngineTemperature(telemetry.getEngineTemperature());
        return entity;
    }
}
