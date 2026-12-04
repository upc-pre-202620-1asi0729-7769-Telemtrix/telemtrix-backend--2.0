package com.acme.motus.maintenancemanagement.domain.model.commands;

import com.acme.motus.maintenancemanagement.domain.model.valueobjects.MaintenanceType;

import java.math.BigDecimal;
import java.time.Instant;

public record ScheduleMaintenanceOrderCommand(
        Long vehicleId,
        MaintenanceType type,
        String description,
        Instant scheduledDate,
        BigDecimal cost) {

    public ScheduleMaintenanceOrderCommand {
        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle id must be a positive number");
        }
        if (type == null) {
            throw new IllegalArgumentException("Type is required");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description is required");
        }
        if (scheduledDate == null) {
            throw new IllegalArgumentException("Scheduled date is required");
        }
        if (cost == null || cost.signum() < 0) {
            throw new IllegalArgumentException("Cost must be zero or greater");
        }
    }
}
