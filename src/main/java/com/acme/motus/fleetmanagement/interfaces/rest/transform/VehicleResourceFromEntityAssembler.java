package com.acme.motus.fleetmanagement.interfaces.rest.transform;

import com.acme.motus.fleetmanagement.domain.model.aggregates.Vehicle;
import com.acme.motus.fleetmanagement.interfaces.rest.resources.VehicleResource;

public final class VehicleResourceFromEntityAssembler {

    private VehicleResourceFromEntityAssembler() {
    }

    public static VehicleResource toResourceFromEntity(Vehicle vehicle) {
        return new VehicleResource(
                vehicle.getId(),
                vehicle.getPlate().value(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getYear(),
                vehicle.getOdometer(),
                vehicle.getStatus().name());
    }
}
