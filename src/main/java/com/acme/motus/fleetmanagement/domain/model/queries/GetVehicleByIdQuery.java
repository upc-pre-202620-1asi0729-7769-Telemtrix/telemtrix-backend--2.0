package com.acme.motus.fleetmanagement.domain.model.queries;

public record GetVehicleByIdQuery(Long vehicleId) {

    public GetVehicleByIdQuery {
        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle id must be a positive number");
        }
    }
}
