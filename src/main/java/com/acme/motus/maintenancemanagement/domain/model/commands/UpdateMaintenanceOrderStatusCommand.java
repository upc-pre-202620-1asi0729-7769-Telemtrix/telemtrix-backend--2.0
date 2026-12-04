package com.acme.motus.maintenancemanagement.domain.model.commands;

import com.acme.motus.maintenancemanagement.domain.model.valueobjects.MaintenanceStatus;

public record UpdateMaintenanceOrderStatusCommand(Long orderId, MaintenanceStatus status) {

    public UpdateMaintenanceOrderStatusCommand {
        if (orderId == null || orderId <= 0) {
            throw new IllegalArgumentException("Maintenance order id must be a positive number");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status is required");
        }
    }
}
