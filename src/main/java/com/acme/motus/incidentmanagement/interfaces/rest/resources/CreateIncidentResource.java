package com.acme.motus.incidentmanagement.interfaces.rest.resources;

import com.acme.motus.incidentmanagement.domain.model.valueobjects.Severity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;

@Schema(description = "Data required to report an incident")
public record CreateIncidentResource(
        @Schema(description = "Vehicle involved", example = "2")
        @NotNull(message = "{validation.required}")
        @Positive(message = "{validation.positive}")
        Long vehicleId,

        @Schema(description = "What happened", example = "Fuga de aceite en el motor")
        @NotBlank(message = "{validation.required}")
        @Size(max = 500, message = "{validation.size}")
        String description,

        @Schema(description = "Severity", example = "HIGH")
        @NotNull(message = "{validation.required}")
        Severity severity,

        @Schema(description = "Moment of the incident (UTC). Defaults to the server time", example = "2023-10-25T08:30:00Z", nullable = true)
        Instant date,

        @Schema(description = "Driver id. Ignored for drivers (their own id is taken from the JWT); optional for fleet managers, who default to themselves",
                example = "1", nullable = true)
        @Positive(message = "{validation.positive}")
        Long driverId) {
}
