package com.acme.motus.fleetmanagement.interfaces.rest.resources;

import com.acme.motus.fleetmanagement.domain.model.valueobjects.VehicleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Schema(description = "Data required to register a vehicle")
public record CreateVehicleResource(
        @Schema(description = "License plate", example = "ABC-123")
        @NotBlank(message = "{validation.required}")
        @Pattern(regexp = "^[A-Za-z0-9]{2,4}-[A-Za-z0-9]{3,6}$", message = "{validation.plate.invalid}")
        String plate,

        @Schema(description = "Brand", example = "Toyota")
        @NotBlank(message = "{validation.required}")
        @Size(max = 60, message = "{validation.size}")
        String brand,

        @Schema(description = "Model", example = "Hiace")
        @NotBlank(message = "{validation.required}")
        @Size(max = 60, message = "{validation.size}")
        String model,

        @Schema(description = "Manufacturing year", example = "2020")
        @NotNull(message = "{validation.required}")
        @Min(value = 1950, message = "{validation.min}")
        @Max(value = 2100, message = "{validation.max}")
        Integer year,

        @Schema(description = "Odometer reading in kilometers", example = "45000")
        @NotNull(message = "{validation.required}")
        @PositiveOrZero(message = "{validation.positive.or.zero}")
        Integer odometer,

        @Schema(description = "Initial status (defaults to AVAILABLE)", example = "AVAILABLE", nullable = true)
        VehicleStatus status) {
}
