package com.acme.motus.fleetmanagement.domain.model.commands;

import com.acme.motus.fleetmanagement.domain.model.valueobjects.VehicleStatus;

public record ChangeVehicleStatusCommand(Long vehicleId, VehicleStatus status) {

    public ChangeVehicleStatusCommand {
        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle id must be a positive number");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status is required");
        }
    }
}
