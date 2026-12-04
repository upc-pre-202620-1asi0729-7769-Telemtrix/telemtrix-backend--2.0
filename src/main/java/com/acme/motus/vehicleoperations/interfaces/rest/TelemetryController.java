package com.acme.motus.vehicleoperations.interfaces.rest;

import com.acme.motus.shared.interfaces.rest.resources.PageResource;
import com.acme.motus.shared.interfaces.rest.transform.ResponseEntityAssembler;
import com.acme.motus.vehicleoperations.application.commandservices.TelemetryCommandService;
import com.acme.motus.vehicleoperations.application.queryservices.TelemetryQueryService;
import com.acme.motus.vehicleoperations.domain.model.queries.GetLatestTelemetryQuery;
import com.acme.motus.vehicleoperations.domain.model.queries.GetTelemetryByVehicleIdQuery;
import com.acme.motus.vehicleoperations.interfaces.rest.resources.RecordTelemetryResource;
import com.acme.motus.vehicleoperations.interfaces.rest.resources.TelemetryResource;
import com.acme.motus.vehicleoperations.interfaces.rest.transform.RecordTelemetryCommandFromResourceAssembler;
import com.acme.motus.vehicleoperations.interfaces.rest.transform.TelemetryResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/telemetry", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Telemetry", description = "Live vehicle telemetry")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class TelemetryController {

    private final TelemetryCommandService telemetryCommandService;
    private final TelemetryQueryService telemetryQueryService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('DRIVER', 'FLEET_MANAGER')")
    @Operation(summary = "Ingest a telemetry reading", description = "Drivers and fleet managers can send readings for an existing vehicle.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Reading recorded",
                    content = @Content(schema = @Schema(implementation = TelemetryResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body or values out of range"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Requires DRIVER or FLEET_MANAGER role"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found")
    })
    public ResponseEntity<?> recordTelemetry(@Valid @RequestBody RecordTelemetryResource resource) {
        var command = RecordTelemetryCommandFromResourceAssembler.toCommandFromResource(resource);
        var result = telemetryCommandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                TelemetryResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.CREATED);
    }

    @GetMapping("/vehicle/{vehicleId}")
    @Operation(summary = "List telemetry of a vehicle", description = "Paginated, newest first. Available to both roles.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of readings"),
            @ApiResponse(responseCode = "400", description = "Invalid page or size"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    })
    public ResponseEntity<?> getTelemetryByVehicleId(
            @Parameter(description = "Vehicle id", example = "1") @PathVariable Long vehicleId,
            @Parameter(description = "Zero-based page index", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (1-100)", example = "20")
            @RequestParam(defaultValue = "20") int size) {
        var query = new GetTelemetryByVehicleIdQuery(vehicleId, page, size);
        List<TelemetryResource> content = telemetryQueryService.handle(query).stream()
                .map(TelemetryResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        long total = telemetryQueryService.countByVehicleId(vehicleId);
        return ResponseEntity.ok(PageResource.of(content, page, size, total));
    }

    @GetMapping("/vehicle/{vehicleId}/latest")
    @Operation(summary = "Get the latest reading of a vehicle", description = "Available to both roles.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Latest reading",
                    content = @Content(schema = @Schema(implementation = TelemetryResource.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "404", description = "No telemetry for this vehicle")
    })
    public ResponseEntity<?> getLatestTelemetry(
            @Parameter(description = "Vehicle id", example = "1") @PathVariable Long vehicleId) {
        var latest = telemetryQueryService.handle(new GetLatestTelemetryQuery(vehicleId));
        return ResponseEntityAssembler.toResponseEntityFromOptional(
                latest,
                TelemetryResourceFromEntityAssembler::toResourceFromEntity,
                "error.telemetry.not_found",
                "No telemetry was found for vehicle " + vehicleId);
    }
}
