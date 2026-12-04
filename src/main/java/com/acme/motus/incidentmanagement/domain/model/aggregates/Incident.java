package com.acme.motus.incidentmanagement.domain.model.aggregates;

import com.acme.motus.incidentmanagement.domain.model.events.IncidentReportedEvent;
import com.acme.motus.incidentmanagement.domain.model.valueobjects.IncidentStatus;
import com.acme.motus.incidentmanagement.domain.model.valueobjects.Severity;
import com.acme.motus.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Objects;

/**
 * Incident reported by a driver about a vehicle.
 * References to the vehicle and the driver are kept by id only (other bounded contexts).
 */
@NullMarked
@Getter
public class Incident extends AbstractDomainAggregateRoot {

    private static final int MAX_DESCRIPTION = 500;

    private @Nullable Long id;
    private final Long vehicleId;
    private final Long driverId;
    private final String description;
    private final Severity severity;
    private final Instant date;
    private IncidentStatus status;
    private @Nullable Long maintenanceOrderId;

    private Incident(@Nullable Long id,
                     Long vehicleId,
                     Long driverId,
                     String description,
                     Severity severity,
                     Instant date,
                     @Nullable IncidentStatus status,
                     @Nullable Long maintenanceOrderId) {
        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle id must be a positive number");
        }
        if (driverId == null || driverId <= 0) {
            throw new IllegalArgumentException("Driver id must be a positive number");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description is required");
        }
        String trimmed = description.trim();
        if (trimmed.length() > MAX_DESCRIPTION) {
            throw new IllegalArgumentException("Description must not exceed " + MAX_DESCRIPTION + " characters");
        }
        this.id = id;
        this.vehicleId = vehicleId;
        this.driverId = driverId;
        this.description = trimmed;
        this.severity = Objects.requireNonNull(severity, "severity is required");
        this.date = Objects.requireNonNull(date, "date is required");
        // Rows created before statuses existed have no status: they are still open.
        this.status = status == null ? IncidentStatus.OPEN : status;
        this.maintenanceOrderId = maintenanceOrderId;
    }

    /**
     * Reports a new incident (no identity yet). When date is null the current instant is used.
     */
    public static Incident report(Long vehicleId,
                                  Long driverId,
                                  String description,
                                  Severity severity,
                                  @Nullable Instant date) {
        return new Incident(null, vehicleId, driverId, description, severity,
                date == null ? Instant.now() : date, IncidentStatus.OPEN, null);
    }

    /**
     * Rebuilds an incident from persisted state. Registers no events.
     */
    public static Incident reconstitute(Long id,
                                        Long vehicleId,
                                        Long driverId,
                                        String description,
                                        Severity severity,
                                        Instant date,
                                        @Nullable IncidentStatus status,
                                        @Nullable Long maintenanceOrderId) {
        Objects.requireNonNull(id, "id is required to reconstitute an Incident");
        return new Incident(id, vehicleId, driverId, description, severity, date, status, maintenanceOrderId);
    }

    /**
     * Called by the repository adapter once the identity has been assigned, to register the reporting event.
     */
    public void onCreated() {
        Objects.requireNonNull(id, "id must be assigned before onCreated()");
        registerDomainEvent(new IncidentReportedEvent(id, vehicleId, driverId, severity, Instant.now()));
    }

    /**
     * The fleet manager decided to give maintenance to this incident and linked the order that does it.
     */
    public void assignMaintenanceOrder(Long orderId) {
        if (orderId == null || orderId <= 0) {
            throw new IllegalArgumentException("Maintenance order id must be a positive number");
        }
        if (status == IncidentStatus.RESOLVED) {
            throw new IllegalStateException("A resolved incident cannot be sent to maintenance again");
        }
        this.maintenanceOrderId = orderId;
        this.status = IncidentStatus.IN_MAINTENANCE;
    }

    /**
     * The fleet manager marks the incident as solved.
     */
    public void resolve() {
        if (status == IncidentStatus.RESOLVED) {
            throw new IllegalStateException("The incident is already resolved");
        }
        this.status = IncidentStatus.RESOLVED;
    }

    public boolean isCritical() {
        return severity == Severity.HIGH;
    }
}
