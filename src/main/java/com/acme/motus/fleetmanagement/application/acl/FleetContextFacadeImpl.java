package com.acme.motus.fleetmanagement.application.acl;

import com.acme.motus.fleetmanagement.application.commandservices.VehicleCommandService;
import com.acme.motus.fleetmanagement.application.queryservices.VehicleQueryService;
import com.acme.motus.fleetmanagement.domain.model.aggregates.Vehicle;
import com.acme.motus.fleetmanagement.domain.model.commands.ChangeVehicleStatusCommand;
import com.acme.motus.fleetmanagement.domain.model.queries.GetVehicleByIdQuery;
import com.acme.motus.fleetmanagement.domain.model.valueobjects.VehicleStatus;
import com.acme.motus.shared.application.result.ApplicationError;
import com.acme.motus.shared.application.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FleetContextFacadeImpl implements FleetContextFacade {

    private final VehicleQueryService vehicleQueryService;
    private final VehicleCommandService vehicleCommandService;

    @Override
    @Transactional(readOnly = true)
    public boolean existsVehicleById(Long vehicleId) {
        if (vehicleId == null || vehicleId <= 0) {
            return false;
        }
        return vehicleQueryService.handle(new GetVehicleByIdQuery(vehicleId)).isPresent();
    }

    @Override
    @Transactional
    public void markVehicleInMaintenance(Long vehicleId) {
        changeStatus(vehicleId, VehicleStatus.IN_MAINTENANCE);
    }

    @Override
    @Transactional
    public void markVehicleAvailable(Long vehicleId) {
        changeStatus(vehicleId, VehicleStatus.AVAILABLE);
    }

    private void changeStatus(Long vehicleId, VehicleStatus target) {
        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle id must be a positive number");
        }
        Vehicle vehicle = vehicleQueryService.handle(new GetVehicleByIdQuery(vehicleId))
                .orElseThrow(() -> new IllegalArgumentException("Vehicle with id " + vehicleId + " was not found"));
        if (vehicle.getStatus() == target) {
            return;
        }
        Result<Vehicle, ApplicationError> result =
                vehicleCommandService.handle(new ChangeVehicleStatusCommand(vehicleId, target));
        if (result instanceof Result.Failure<Vehicle, ApplicationError> failure) {
            throw new IllegalStateException(failure.error().message());
        }
    }
}
