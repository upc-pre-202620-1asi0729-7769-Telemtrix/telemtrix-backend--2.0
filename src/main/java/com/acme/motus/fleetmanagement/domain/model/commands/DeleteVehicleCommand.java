package com.acme.motus.fleetmanagement.domain.model.commands;

public record DeleteVehicleCommand(Long vehicleId) {

    public DeleteVehicleCommand {
        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle id must be a positive number");
        }
    }
}
