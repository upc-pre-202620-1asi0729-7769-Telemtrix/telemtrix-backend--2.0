package com.acme.motus.vehicleoperations.interfaces.rest.transform;

import com.acme.motus.vehicleoperations.domain.model.commands.RecordTelemetryCommand;
import com.acme.motus.vehicleoperations.interfaces.rest.resources.RecordTelemetryResource;

public final class RecordTelemetryCommandFromResourceAssembler {

    private RecordTelemetryCommandFromResourceAssembler() {
    }

    public static RecordTelemetryCommand toCommandFromResource(RecordTelemetryResource resource) {
        return new RecordTelemetryCommand(
                resource.vehicleId(),
                resource.timestamp(),
                resource.latitude(),
                resource.longitude(),
                resource.speed(),
                resource.fuelLevel(),
                resource.engineTemperature());
    }
}
