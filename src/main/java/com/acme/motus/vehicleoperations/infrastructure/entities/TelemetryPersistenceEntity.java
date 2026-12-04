package com.acme.motus.vehicleoperations.infrastructure.entities;

import com.acme.motus.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "telemetries",
        indexes = @Index(name = "idx_telemetries_vehicle_id_timestamp", columnList = "vehicle_id, timestamp"))
@Getter
@Setter
@NoArgsConstructor
public class TelemetryPersistenceEntity extends AuditableAbstractPersistenceEntity {

    @Column(name = "vehicle_id", nullable = false)
    private Long vehicleId;

    @Column(name = "timestamp", nullable = false)
    private Instant timestamp;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Column(nullable = false)
    private double speed;

    @Column(name = "fuel_level", nullable = false)
    private double fuelLevel;

    @Column(name = "engine_temperature", nullable = false)
    private double engineTemperature;
}
