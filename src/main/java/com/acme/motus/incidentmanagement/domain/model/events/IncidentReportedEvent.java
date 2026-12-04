package com.acme.motus.incidentmanagement.domain.model.events;

import com.acme.motus.incidentmanagement.domain.model.valueobjects.Severity;

import java.time.Instant;

/**
 * Raised once an incident has been persisted.
 */
public record IncidentReportedEvent(
        Long incidentId,
        Long vehicleId,
        Long driverId,
        Severity severity,
        Instant occurredOn) {
}
