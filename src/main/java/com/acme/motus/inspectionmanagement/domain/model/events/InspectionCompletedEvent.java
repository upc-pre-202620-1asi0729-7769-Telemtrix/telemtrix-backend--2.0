package com.acme.motus.inspectionmanagement.domain.model.events;

import java.time.Instant;

/**
 * Raised once an inspection has been persisted.
 */
public record InspectionCompletedEvent(
        Long inspectionId,
        Long vehicleId,
        Long inspectorId,
        boolean hasFailures,
        Instant occurredOn) {
}
