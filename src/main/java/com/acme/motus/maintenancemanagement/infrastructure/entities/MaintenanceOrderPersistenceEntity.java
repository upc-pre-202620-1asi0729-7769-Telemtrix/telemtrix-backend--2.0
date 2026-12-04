package com.acme.motus.maintenancemanagement.infrastructure.entities;

import com.acme.motus.maintenancemanagement.domain.model.valueobjects.MaintenanceStatus;
import com.acme.motus.maintenancemanagement.domain.model.valueobjects.MaintenanceType;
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

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "maintenance_orders",
        indexes = {
                @Index(name = "idx_maintenance_orders_vehicle_id", columnList = "vehicle_id"),
                @Index(name = "idx_maintenance_orders_status", columnList = "status")
        })
@Getter
@Setter
@NoArgsConstructor
public class MaintenanceOrderPersistenceEntity extends AuditableAbstractPersistenceEntity {

    @Column(name = "vehicle_id", nullable = false)
    private Long vehicleId;

    @Enumerated(EnumType.STRING)
    @Column(name = "maintenance_type", nullable = false, length = 15)
    private MaintenanceType type;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(name = "scheduled_date", nullable = false)
    private Instant scheduledDate;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal cost;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private MaintenanceStatus status;
}
