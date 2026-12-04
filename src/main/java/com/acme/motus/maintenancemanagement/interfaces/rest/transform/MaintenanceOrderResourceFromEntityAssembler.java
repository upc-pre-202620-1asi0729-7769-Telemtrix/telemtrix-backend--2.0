package com.acme.motus.maintenancemanagement.interfaces.rest.transform;

import com.acme.motus.maintenancemanagement.domain.model.aggregates.MaintenanceOrder;
import com.acme.motus.maintenancemanagement.interfaces.rest.resources.MaintenanceOrderResource;

public final class MaintenanceOrderResourceFromEntityAssembler {

    private MaintenanceOrderResourceFromEntityAssembler() {
    }

    public static MaintenanceOrderResource toResourceFromEntity(MaintenanceOrder order) {
        return new MaintenanceOrderResource(
                order.getId(),
                order.getVehicleId(),
                order.getType().name(),
                order.getDescription(),
                order.getScheduledDate(),
                order.getCost(),
                order.getStatus().name());
    }
}
