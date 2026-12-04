package com.acme.motus.maintenancemanagement.interfaces.rest.resources;

import com.acme.motus.maintenancemanagement.domain.model.valueobjects.MaintenanceType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Data required to schedule a maintenance order. The order starts as PENDING")
public record ScheduleMaintenanceOrderResource(
        @Schema(description = "Vehicle to service", example = "3")
        @NotNull(message = "{validation.required}")
        @Positive(message = "{validation.positive}")
        Long vehicleId,

        @Schema(description = "Maintenance type", example = "PREVENTIVE")
        @NotNull(message = "{validation.required}")
        MaintenanceType type,

        @Schema(description = "Work description", example = "Cambio de pastillas de freno")
        @NotBlank(message = "{validation.required}")
        @Size(max = 500, message = "{validation.size}")
        String description,

        @Schema(description = "Scheduled moment (UTC)", example = "2023-10-29T10:00:00Z")
        @NotNull(message = "{validation.date.required}")
        Instant scheduledDate,

        @Schema(description = "Estimated cost", example = "120.00")
        @NotNull(message = "{validation.required}")
        @PositiveOrZero(message = "{validation.positive.or.zero}")
        @Digits(integer = 10, fraction = 2, message = "{validation.positive.or.zero}")
        BigDecimal cost) {
}
