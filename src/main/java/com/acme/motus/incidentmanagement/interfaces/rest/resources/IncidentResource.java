package com.acme.motus.incidentmanagement.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "A reported incident")
public record IncidentResource(
        @Schema(description = "Incident id", example = "1")
        Long id,

        @Schema(description = "Vehicle id", example = "2")
        Long vehicleId,

        @Schema(description = "Driver id", example = "1")
        Long driverId,

        @Schema(description = "Description", example = "Fuga de aceite en el motor")
        String description,

        @Schema(description = "Severity", example = "HIGH", allowableValues = {"LOW", "MEDIUM", "HIGH"})
        String severity,

        @Schema(description = "Moment of the incident (UTC)", example = "2023-10-25T08:30:00Z")
        Instant date,

        @Schema(description = "Status, changed only by a fleet manager", example = "OPEN",
                allowableValues = {"OPEN", "IN_MAINTENANCE", "RESOLVED"})
        String status,

        @Schema(description = "Maintenance order linked by the fleet manager (null while OPEN)", example = "3",
                nullable = true)
        Long maintenanceOrderId) {
}
