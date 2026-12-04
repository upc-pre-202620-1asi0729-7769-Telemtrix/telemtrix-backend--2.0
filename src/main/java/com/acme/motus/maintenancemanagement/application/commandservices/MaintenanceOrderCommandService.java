package com.acme.motus.maintenancemanagement.application.commandservices;

import com.acme.motus.maintenancemanagement.domain.model.aggregates.MaintenanceOrder;
import com.acme.motus.maintenancemanagement.domain.model.commands.ScheduleMaintenanceOrderCommand;
import com.acme.motus.maintenancemanagement.domain.model.commands.UpdateMaintenanceOrderStatusCommand;
import com.acme.motus.shared.application.result.ApplicationError;
import com.acme.motus.shared.application.result.Result;

/**
 * Write-side use cases for maintenance orders.
 */
public interface MaintenanceOrderCommandService {

    /**
     * Schedules a new order (always PENDING). Fails with not found when the vehicle does not exist.
     */
    Result<MaintenanceOrder, ApplicationError> handle(ScheduleMaintenanceOrderCommand command);

    /**
     * Moves the order through its lifecycle. Completing an order returns the vehicle to service.
     */
    Result<MaintenanceOrder, ApplicationError> handle(UpdateMaintenanceOrderStatusCommand command);
}
