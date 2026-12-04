package com.acme.motus.maintenancemanagement.application.internal.commandservices;

import com.acme.motus.fleetmanagement.application.acl.FleetContextFacade;
import com.acme.motus.maintenancemanagement.application.commandservices.MaintenanceOrderCommandService;
import com.acme.motus.maintenancemanagement.domain.model.aggregates.MaintenanceOrder;
import com.acme.motus.maintenancemanagement.domain.model.commands.ScheduleMaintenanceOrderCommand;
import com.acme.motus.maintenancemanagement.domain.model.commands.UpdateMaintenanceOrderStatusCommand;
import com.acme.motus.maintenancemanagement.domain.model.valueobjects.MaintenanceStatus;
import com.acme.motus.maintenancemanagement.domain.repositories.MaintenanceOrderRepository;
import com.acme.motus.shared.application.result.ApplicationError;
import com.acme.motus.shared.application.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaintenanceOrderCommandServiceImpl implements MaintenanceOrderCommandService {

    private final MaintenanceOrderRepository maintenanceOrderRepository;
    private final FleetContextFacade fleetContextFacade;

    @Override
    @Transactional
    public Result<MaintenanceOrder, ApplicationError> handle(ScheduleMaintenanceOrderCommand command) {
        if (!fleetContextFacade.existsVehicleById(command.vehicleId())) {
            return Result.failure(ApplicationError.notFound(
                    "error.vehicle.not_found",
                    "Vehicle with id " + command.vehicleId() + " was not found"));
        }
        try {
            MaintenanceOrder order = MaintenanceOrder.schedule(
                    command.vehicleId(),
                    command.type(),
                    command.description(),
                    command.scheduledDate(),
                    command.cost());
            return Result.success(maintenanceOrderRepository.save(order));
        } catch (IllegalArgumentException ex) {
            return Result.failure(ApplicationError.validationError("error.validation.invalid_argument", ex.getMessage()));
        }
    }

    /**
     * The order transition is validated in memory first. The vehicle status change in the fleet
     * context runs in the same transaction and is deliberately NOT wrapped in a try/catch: if it
     * fails, the whole transaction rolls back and the global exception handler answers.
     */
    @Override
    @Transactional
    public Result<MaintenanceOrder, ApplicationError> handle(UpdateMaintenanceOrderStatusCommand command) {
        Optional<MaintenanceOrder> found = maintenanceOrderRepository.findById(command.orderId());
        if (found.isEmpty()) {
            return Result.failure(ApplicationError.notFound(
                    "error.maintenance.not_found",
                    "Maintenance order with id " + command.orderId() + " was not found"));
        }
        MaintenanceOrder order = found.get();
        try {
            order.changeStatus(command.status());
        } catch (IllegalStateException ex) {
            return Result.failure(ApplicationError.businessRuleViolation(
                    "error.maintenance.invalid_status_transition", ex.getMessage()));
        }

        MaintenanceOrder saved = maintenanceOrderRepository.save(order);

        if (command.status() == MaintenanceStatus.IN_PROGRESS) {
            fleetContextFacade.markVehicleInMaintenance(saved.getVehicleId());
        } else if (command.status() == MaintenanceStatus.COMPLETED) {
            fleetContextFacade.markVehicleAvailable(saved.getVehicleId());
        }
        return Result.success(saved);
    }
}
