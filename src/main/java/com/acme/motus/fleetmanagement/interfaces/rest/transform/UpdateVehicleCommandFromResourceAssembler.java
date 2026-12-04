package com.acme.motus.fleetmanagement.interfaces.rest.transform;

import com.acme.motus.fleetmanagement.domain.model.commands.UpdateVehicleCommand;
import com.acme.motus.fleetmanagement.interfaces.rest.resources.UpdateVehicleResource;

public final class UpdateVehicleCommandFromResourceAssembler {

    private UpdateVehicleCommandFromResourceAssembler() {
    }

    public static UpdateVehicleCommand toCommandFromResource(Long vehicleId, UpdateVehicleResource resource) {
        return new UpdateVehicleCommand(
                vehicleId,
                resource.plate(),
                resource.brand(),
                resource.model(),
                resource.year(),
                resource.odometer());
    }
}
