package com.acme.motus.fleetmanagement.domain.model.commands;

import com.acme.motus.fleetmanagement.domain.model.valueobjects.VehicleStatus;
import org.jspecify.annotations.Nullable;

/**
 * Registers a new vehicle. When status is null the vehicle starts as AVAILABLE.
 */
public record CreateVehicleCommand(
        String plate,
        String brand,
        String model,
        int year,
        int odometer,
        @Nullable VehicleStatus status) {

    public CreateVehicleCommand {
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
