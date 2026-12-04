package com.acme.motus.maintenancemanagement.domain.model.aggregates;

import com.acme.motus.maintenancemanagement.domain.model.events.MaintenanceOrderScheduledEvent;
import com.acme.motus.maintenancemanagement.domain.model.valueobjects.MaintenanceStatus;
import com.acme.motus.maintenancemanagement.domain.model.valueobjects.MaintenanceType;
import com.acme.motus.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Maintenance order for a vehicle. Lifecycle: PENDING -> IN_PROGRESS -> COMPLETED.
 * {@link #cancel()} aborts work in progress and returns the order to PENDING
 * (the status model has no CANCELLED state).
 */
@NullMarked
@Getter
public class MaintenanceOrder extends AbstractDomainAggregateRoot {

    private static final int MAX_DESCRIPTION = 500;

    private @Nullable Long id;
    private final Long vehicleId;
    private final MaintenanceType type;
    private final String description;
    private final Instant scheduledDate;
    private final BigDecimal cost;
    private MaintenanceStatus status;

    private MaintenanceOrder(@Nullable Long id,
                             Long vehicleId,
                             MaintenanceType type,
                             String description,
                             Instant scheduledDate,
                             BigDecimal cost,
                             MaintenanceStatus status) {
        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle id must be a positive number");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description is required");
        }
        String trimmed = description.trim();
        if (trimmed.length() > MAX_DESCRIPTION) {
            throw new IllegalArgumentException("Description must not exceed " + MAX_DESCRIPTION + " characters");
        }
        Objects.requireNonNull(cost, "cost is required");
        if (cost.signum() < 0) {
            throw new IllegalArgumentException("Cost must be zero or greater");
        }
        this.id = id;
        this.vehicleId = vehicleId;
        this.type = Objects.requireNonNull(type, "type is required");
        this.description = trimmed;
        this.scheduledDate = Objects.requireNonNull(scheduledDate, "scheduledDate is required");
        this.cost = cost;
        this.status = Objects.requireNonNull(status, "status is required");
    }

    /**
     * Schedules a new order (no identity yet). It always starts as PENDING.
     */
    public static MaintenanceOrder schedule(Long vehicleId,
                                            MaintenanceType type,
                                            String description,
                                            Instant scheduledDate,
                                            BigDecimal cost) {
        return new MaintenanceOrder(null, vehicleId, type, description, scheduledDate, cost,
                MaintenanceStatus.PENDING);
    }

    /**
     * Rebuilds an order from persisted state. Registers no events.
     */
    public static MaintenanceOrder reconstitute(Long id,
                                                Long vehicleId,
                                                MaintenanceType type,
                                                String description,
                                                Instant scheduledDate,
                                                BigDecimal cost,
                                                MaintenanceStatus status) {
        Objects.requireNonNull(id, "id is required to reconstitute a MaintenanceOrder");
        return new MaintenanceOrder(id, vehicleId, type, description, scheduledDate, cost, status);
    }

    /**
     * Called by the repository adapter once the identity has been assigned, to register the scheduling event.
     */
    public void onCreated() {
        Objects.requireNonNull(id, "id must be assigned before onCreated()");
        registerDomainEvent(new MaintenanceOrderScheduledEvent(id, vehicleId, type, scheduledDate, Instant.now()));
    }

    /**
     * PENDING -> IN_PROGRESS.
     */
    public void start() {
        if (status != MaintenanceStatus.PENDING) {
            throw new IllegalStateException("Only pending orders can be started (current: " + status + ")");
        }
        this.status = MaintenanceStatus.IN_PROGRESS;
    }

    /**
     * IN_PROGRESS -> COMPLETED.
     */
    public void complete() {
        if (status != MaintenanceStatus.IN_PROGRESS) {
            throw new IllegalStateException("Only in-progress orders can be completed (current: " + status + ")");
        }
        this.status = MaintenanceStatus.COMPLETED;
    }

    /**
     * IN_PROGRESS -> PENDING (abort the work in progress).
     */
    public void cancel() {
        if (status != MaintenanceStatus.IN_PROGRESS) {
            throw new IllegalStateException("Only in-progress orders can be cancelled (current: " + status + ")");
        }
        this.status = MaintenanceStatus.PENDING;
    }

    /**
     * Applies the target status through the matching business method.
     */
    public void changeStatus(MaintenanceStatus target) {
        Objects.requireNonNull(target, "target status is required");
        switch (target) {
            case IN_PROGRESS -> start();
            case COMPLETED -> complete();
            case PENDING -> cancel();
        }
    }

    public boolean isCompleted() {
        return status == MaintenanceStatus.COMPLETED;
    }
}
