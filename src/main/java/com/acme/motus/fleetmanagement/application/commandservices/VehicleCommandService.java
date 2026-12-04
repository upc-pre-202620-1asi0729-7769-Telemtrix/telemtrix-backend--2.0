package com.acme.motus.fleetmanagement.application.commandservices;

import com.acme.motus.fleetmanagement.domain.model.aggregates.Vehicle;
import com.acme.motus.fleetmanagement.domain.model.commands.ChangeVehicleStatusCommand;
import com.acme.motus.fleetmanagement.domain.model.commands.CreateVehicleCommand;
import com.acme.motus.fleetmanagement.domain.model.commands.DeleteVehicleCommand;
import com.acme.motus.fleetmanagement.domain.model.commands.UpdateVehicleCommand;
import com.acme.motus.shared.application.result.ApplicationError;
import com.acme.motus.shared.application.result.Result;

/**
 * Write-side use cases for vehicles.
 */
public interface VehicleCommandService {

    /**
     * Registers a vehicle. Fails with a conflict when the plate already exists.
     */
    Result<Vehicle, ApplicationError> handle(CreateVehicleCommand command);

    /**
     * Updates a vehicle. Fails with not found, conflict (plate taken) or business rule violation (odometer going backwards).
     */
    Result<Vehicle, ApplicationError> handle(UpdateVehicleCommand command);

    /**
     * Changes the status through the aggregate's business methods; invalid transitions are rejected.
     */
    Result<Vehicle, ApplicationError> handle(ChangeVehicleStatusCommand command);

    /**
     * Deletes a vehicle and answers with the deleted id.
     */
    Result<Long, ApplicationError> handle(DeleteVehicleCommand command);
}
