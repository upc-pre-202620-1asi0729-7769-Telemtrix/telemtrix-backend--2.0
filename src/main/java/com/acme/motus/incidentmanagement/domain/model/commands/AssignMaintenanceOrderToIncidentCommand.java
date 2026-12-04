package com.acme.motus.incidentmanagement.domain.model.commands;

public record AssignMaintenanceOrderToIncidentCommand(Long incidentId, Long maintenanceOrderId) {

    public AssignMaintenanceOrderToIncidentCommand {
        if (incidentId == null || incidentId <= 0) {
            throw new IllegalArgumentException("Incident id must be a positive number");
        }
        if (maintenanceOrderId == null || maintenanceOrderId <= 0) {
            throw new IllegalArgumentException("Maintenance order id must be a positive number");
        }
    }
}
