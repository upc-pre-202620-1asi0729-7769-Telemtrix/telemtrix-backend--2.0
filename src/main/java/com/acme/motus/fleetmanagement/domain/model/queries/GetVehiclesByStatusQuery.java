package com.acme.motus.fleetmanagement.domain.model.queries;

import com.acme.motus.fleetmanagement.domain.model.valueobjects.VehicleStatus;

public record GetVehiclesByStatusQuery(VehicleStatus status) {

    public GetVehiclesByStatusQuery {
        if (status == null) {
            throw new IllegalArgumentException("Status is required");
        }
    }
}
