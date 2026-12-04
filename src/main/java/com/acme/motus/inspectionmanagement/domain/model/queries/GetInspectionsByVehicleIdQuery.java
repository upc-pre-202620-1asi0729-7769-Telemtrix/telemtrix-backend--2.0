package com.acme.motus.inspectionmanagement.domain.model.queries;

public record GetInspectionsByVehicleIdQuery(Long vehicleId) {

    public GetInspectionsByVehicleIdQuery {
        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle id must be a positive number");
        }
    }
}
