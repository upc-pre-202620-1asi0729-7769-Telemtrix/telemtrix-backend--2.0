package com.acme.motus.incidentmanagement.domain.model.commands;

import com.acme.motus.incidentmanagement.domain.model.valueobjects.Severity;
import org.jspecify.annotations.Nullable;

import java.time.Instant;

/**
 * Reports an incident. When date is null the server time is used.
 */
public record ReportIncidentCommand(
        Long vehicleId,
        Long driverId,
        String description,
        Severity severity,
        @Nullable Instant date) {

    public ReportIncidentCommand {
        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle id must be a positive number");
        }
        if (driverId == null || driverId <= 0) {
            throw new IllegalArgumentException("Driver id must be a positive number");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description is required");
        }
        if (severity == null) {
            throw new IllegalArgumentException("Severity is required");
        }
    }
}
