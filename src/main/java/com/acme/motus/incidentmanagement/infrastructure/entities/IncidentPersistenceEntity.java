package com.acme.motus.incidentmanagement.infrastructure.entities;

import com.acme.motus.incidentmanagement.domain.model.valueobjects.IncidentStatus;
import com.acme.motus.incidentmanagement.domain.model.valueobjects.Severity;
import com.acme.motus.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "incidents",
        indexes = @Index(name = "idx_incidents_vehicle_id", columnList = "vehicle_id"))
@Getter
@Setter
@NoArgsConstructor
public class IncidentPersistenceEntity extends AuditableAbstractPersistenceEntity {

    @Column(name = "vehicle_id", nullable = false)
    private Long vehicleId;

    @Column(name = "driver_id", nullable = false)
    private Long driverId;

    @Column(nullable = false, length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Severity severity;

    @Column(name = "incident_date", nullable = false)
    private Instant date;

    /** Nullable on purpose: rows that existed before statuses were added are read as OPEN. */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private IncidentStatus status;

    @Column(name = "maintenance_order_id")
    private Long maintenanceOrderId;
}
