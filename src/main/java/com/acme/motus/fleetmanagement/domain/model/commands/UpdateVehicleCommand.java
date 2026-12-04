package com.acme.motus.fleetmanagement.domain.model.commands;

import org.jspecify.annotations.Nullable;

/**
 * Updates a vehicle. When odometer is null it is left unchanged.
 */
public record UpdateVehicleCommand(
        Long vehicleId,
        String plate,
        String brand,
        String model,
        int year,
        @Nullable Integer odometer) {

    public UpdateVehicleCommand {
        if (vehicleId == null || vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle id must be a positive number");
        }
        if (plate == null || plate.isBlank()) {
            throw new IllegalArgumentException("Plate is required");
        }
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("Brand is required");
        }
        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException("Model is required");
        }
    }
}
