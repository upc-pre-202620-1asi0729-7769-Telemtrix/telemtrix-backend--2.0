package com.acme.motus.incidentmanagement.domain.model.queries;

public record GetIncidentsByVehicleIdQuery(Long vehicleId) {

    public GetIncidentsByVehicleIdQuery {
        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle id must be a positive number");
        }
    }
}
