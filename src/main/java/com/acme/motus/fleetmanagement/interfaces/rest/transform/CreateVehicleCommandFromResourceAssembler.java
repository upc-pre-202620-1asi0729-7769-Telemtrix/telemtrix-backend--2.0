package com.acme.motus.fleetmanagement.interfaces.rest.transform;

import com.acme.motus.fleetmanagement.domain.model.commands.CreateVehicleCommand;
import com.acme.motus.fleetmanagement.interfaces.rest.resources.CreateVehicleResource;

public final class CreateVehicleCommandFromResourceAssembler {

    private CreateVehicleCommandFromResourceAssembler() {
    }

    public static CreateVehicleCommand toCommandFromResource(CreateVehicleResource resource) {
        return new CreateVehicleCommand(
                resource.plate(),
                resource.brand(),
                resource.model(),
                resource.year(),
                resource.odometer(),
                resource.status());
    }
}
