package com.acme.motus.maintenancemanagement.domain.model.queries;

import com.acme.motus.maintenancemanagement.domain.model.valueobjects.MaintenanceStatus;

public record GetMaintenanceOrdersByStatusQuery(MaintenanceStatus status) {

    public GetMaintenanceOrdersByStatusQuery {
        if (status == null) {
            throw new IllegalArgumentException("Status is required");
        }
    }
}
