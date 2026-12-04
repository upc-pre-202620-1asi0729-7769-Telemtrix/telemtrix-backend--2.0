package com.acme.motus.fleetmanagement.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Schema(description = "Data to update a vehicle. The status is changed through PATCH /{id}/status")
public record UpdateVehicleResource(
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

        @Schema(description = "New odometer reading (cannot be lower than the current one); omit to keep it", example = "46000", nullable = true)
        @PositiveOrZero(message = "{validation.positive.or.zero}")
        Integer odometer) {
}
