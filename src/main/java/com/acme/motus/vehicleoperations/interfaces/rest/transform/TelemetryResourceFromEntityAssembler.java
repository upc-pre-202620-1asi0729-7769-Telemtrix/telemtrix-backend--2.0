package com.acme.motus.vehicleoperations.interfaces.rest.transform;

import com.acme.motus.vehicleoperations.domain.model.aggregates.Telemetry;
import com.acme.motus.vehicleoperations.interfaces.rest.resources.TelemetryResource;

public final class TelemetryResourceFromEntityAssembler {

    private TelemetryResourceFromEntityAssembler() {
    }

    public static TelemetryResource toResourceFromEntity(Telemetry telemetry) {
        return new TelemetryResource(
                telemetry.getId(),
                telemetry.getVehicleId(),
                telemetry.getTimestamp(),
                telemetry.getLatitude(),
                telemetry.getLongitude(),
                telemetry.getSpeed(),
                telemetry.getFuelLevel(),
                telemetry.getEngineTemperature());
    }
}
