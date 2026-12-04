package com.acme.motus.maintenancemanagement.interfaces.rest.transform;

import com.acme.motus.maintenancemanagement.domain.model.commands.ScheduleMaintenanceOrderCommand;
import com.acme.motus.maintenancemanagement.interfaces.rest.resources.ScheduleMaintenanceOrderResource;

public final class ScheduleMaintenanceOrderCommandFromResourceAssembler {

    private ScheduleMaintenanceOrderCommandFromResourceAssembler() {
    }

    public static ScheduleMaintenanceOrderCommand toCommandFromResource(ScheduleMaintenanceOrderResource resource) {
        return new ScheduleMaintenanceOrderCommand(
                resource.vehicleId(),
                resource.type(),
                resource.description(),
                resource.scheduledDate(),
                resource.cost());
    }
}
