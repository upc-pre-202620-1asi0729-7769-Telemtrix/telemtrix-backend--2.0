package com.acme.motus.vehicleoperations.domain.model.aggregates;

import com.acme.motus.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import com.acme.motus.vehicleoperations.domain.model.events.TelemetryRecordedEvent;
import lombok.Getter;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Objects;

/**
 * A single live telemetry reading of a vehicle (position, speed, fuel and engine temperature).
 * Readings are immutable once recorded.
 */
@NullMarked
@Getter
public class Telemetry extends AbstractDomainAggregateRoot {

    private @Nullable Long id;
    private final Long vehicleId;
    private final Instant timestamp;
    private final double latitude;
    private final double longitude;
    private final double speed;
    private final double fuelLevel;
    private final double engineTemperature;

    private Telemetry(@Nullable Long id,
                      Long vehicleId,
                      Instant timestamp,
                      double latitude,
                      double longitude,
                      double speed,
                      double fuelLevel,
                      double engineTemperature) {
        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle id must be a positive number");
        }
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90");
        }
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180");
        }
        if (speed < 0) {
            throw new IllegalArgumentException("Speed must be zero or greater");
        }
        if (fuelLevel < 0 || fuelLevel > 100) {
            throw new IllegalArgumentException("Fuel level must be between 0 and 100");
        }
        if (engineTemperature < -50 || engineTemperature > 300) {
            throw new IllegalArgumentException("Engine temperature must be between -50 and 300");
        }
        this.id = id;
        this.vehicleId = vehicleId;
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp is required");
        this.latitude = latitude;
        this.longitude = longitude;
        this.speed = speed;
        this.fuelLevel = fuelLevel;
        this.engineTemperature = engineTemperature;
    }

    /**
     * Records a new reading (no identity yet). When timestamp is null the current instant is used.
     */
    public static Telemetry record(Long vehicleId,
                                   @Nullable Instant timestamp,
                                   double latitude,
                                   double longitude,
                                   double speed,
                                   double fuelLevel,
                                   double engineTemperature) {
        return new Telemetry(null, vehicleId, timestamp == null ? Instant.now() : timestamp,
                latitude, longitude, speed, fuelLevel, engineTemperature);
    }

    /**
     * Rebuilds a reading from persisted state. Registers no events.
     */
    public static Telemetry reconstitute(Long id,
                                         Long vehicleId,
                                         Instant timestamp,
                                         double latitude,
                                         double longitude,
                                         double speed,
                                         double fuelLevel,
                                         double engineTemperature) {
        Objects.requireNonNull(id, "id is required to reconstitute a Telemetry");
        return new Telemetry(id, vehicleId, timestamp, latitude, longitude, speed, fuelLevel, engineTemperature);
    }

    /**
     * Called by the repository adapter once the identity has been assigned, to register the event.
     */
    public void onCreated() {
        Objects.requireNonNull(id, "id must be assigned before onCreated()");
        registerDomainEvent(new TelemetryRecordedEvent(id, vehicleId, timestamp, fuelLevel, engineTemperature, Instant.now()));
    }
}
