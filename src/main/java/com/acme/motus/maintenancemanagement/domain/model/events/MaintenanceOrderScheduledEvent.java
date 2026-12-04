package com.acme.motus.maintenancemanagement.domain.model.events;

import com.acme.motus.maintenancemanagement.domain.model.valueobjects.MaintenanceType;

import java.time.Instant;

/**
 * Raised once a maintenance order has been persisted.
 */
public record MaintenanceOrderScheduledEvent(
        Long orderId,
        Long vehicleId,
        MaintenanceType type,
        Instant scheduledDate,
        Instant occurredOn) {
}
