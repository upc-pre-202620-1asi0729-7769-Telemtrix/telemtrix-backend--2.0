package com.acme.motus.maintenancemanagement.domain.model.queries;

public record GetMaintenanceOrderByIdQuery(Long orderId) {

    public GetMaintenanceOrderByIdQuery {
        if (orderId == null || orderId <= 0) {
            throw new IllegalArgumentException("Maintenance order id must be a positive number");
        }
    }
}
