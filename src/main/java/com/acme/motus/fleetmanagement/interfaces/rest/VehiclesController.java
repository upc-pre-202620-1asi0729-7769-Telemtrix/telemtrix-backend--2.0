package com.acme.motus.fleetmanagement.interfaces.rest;

import com.acme.motus.fleetmanagement.application.commandservices.VehicleCommandService;
import com.acme.motus.fleetmanagement.application.queryservices.VehicleQueryService;
import com.acme.motus.fleetmanagement.domain.model.commands.ChangeVehicleStatusCommand;
import com.acme.motus.fleetmanagement.domain.model.commands.DeleteVehicleCommand;
import com.acme.motus.fleetmanagement.domain.model.queries.GetAllVehiclesQuery;
import com.acme.motus.fleetmanagement.domain.model.queries.GetVehicleByIdQuery;
import com.acme.motus.fleetmanagement.domain.model.queries.GetVehiclesByStatusQuery;
import com.acme.motus.fleetmanagement.domain.model.valueobjects.VehicleStatus;
import com.acme.motus.fleetmanagement.interfaces.rest.resources.ChangeVehicleStatusResource;
import com.acme.motus.fleetmanagement.interfaces.rest.resources.CreateVehicleResource;
import com.acme.motus.fleetmanagement.interfaces.rest.resources.UpdateVehicleResource;
import com.acme.motus.fleetmanagement.interfaces.rest.resources.VehicleResource;
import com.acme.motus.fleetmanagement.interfaces.rest.transform.CreateVehicleCommandFromResourceAssembler;
import com.acme.motus.fleetmanagement.interfaces.rest.transform.UpdateVehicleCommandFromResourceAssembler;
import com.acme.motus.fleetmanagement.interfaces.rest.transform.VehicleResourceFromEntityAssembler;
import com.acme.motus.shared.interfaces.rest.resources.MessageResource;
import com.acme.motus.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/vehicles", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Vehicles", description = "Fleet vehicle management")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class VehiclesController {

    private final VehicleCommandService vehicleCommandService;
    private final VehicleQueryService vehicleQueryService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('FLEET_MANAGER')")
    @Operation(summary = "Register a vehicle", description = "Only fleet managers can register vehicles. The plate must be unique.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Vehicle created",
                    content = @Content(schema = @Schema(implementation = VehicleResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Requires FLEET_MANAGER role"),
            @ApiResponse(responseCode = "409", description = "Plate already registered")
    })
    public ResponseEntity<?> createVehicle(@Valid @RequestBody CreateVehicleResource resource) {
        var command = CreateVehicleCommandFromResourceAssembler.toCommandFromResource(resource);
        var result = vehicleCommandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                VehicleResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "List vehicles", description = "Lists every vehicle, optionally filtered by status. Available to both roles.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vehicles found",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = VehicleResource.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid status value"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    })
    public ResponseEntity<?> getVehicles(
            @Parameter(description = "Filter by status") @RequestParam(required = false) VehicleStatus status) {
        var vehicles = (status == null)
                ? vehicleQueryService.handle(new GetAllVehiclesQuery())
                : vehicleQueryService.handle(new GetVehiclesByStatusQuery(status));
        List<VehicleResource> resources = vehicles.stream()
                .map(VehicleResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a vehicle by id", description = "Available to both roles.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vehicle found",
                    content = @Content(schema = @Schema(implementation = VehicleResource.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found")
    })
    public ResponseEntity<?> getVehicleById(
            @Parameter(description = "Vehicle id", example = "1") @PathVariable Long id) {
        var vehicle = vehicleQueryService.handle(new GetVehicleByIdQuery(id));
        return ResponseEntityAssembler.toResponseEntityFromOptional(
                vehicle,
                VehicleResourceFromEntityAssembler::toResourceFromEntity,
                "error.vehicle.not_found",
                "Vehicle with id " + id + " was not found");
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('FLEET_MANAGER')")
    @Operation(summary = "Update a vehicle", description = "Only fleet managers can update vehicles. The odometer cannot decrease.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vehicle updated",
                    content = @Content(schema = @Schema(implementation = VehicleResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Requires FLEET_MANAGER role"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found"),
            @ApiResponse(responseCode = "409", description = "Plate already registered"),
            @ApiResponse(responseCode = "422", description = "Odometer cannot decrease")
    })
    public ResponseEntity<?> updateVehicle(
            @Parameter(description = "Vehicle id", example = "1") @PathVariable Long id,
            @Valid @RequestBody UpdateVehicleResource resource) {
        var command = UpdateVehicleCommandFromResourceAssembler.toCommandFromResource(id, resource);
        var result = vehicleCommandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                VehicleResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }

    @PatchMapping(value = "/{id}/status", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('FLEET_MANAGER')")
    @Operation(summary = "Change a vehicle status", description = "Only fleet managers. Moving to the status the vehicle already has is rejected.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status changed",
                    content = @Content(schema = @Schema(implementation = VehicleResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Requires FLEET_MANAGER role"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found"),
            @ApiResponse(responseCode = "422", description = "Status transition not allowed")
    })
    public ResponseEntity<?> changeVehicleStatus(
            @Parameter(description = "Vehicle id", example = "1") @PathVariable Long id,
            @Valid @RequestBody ChangeVehicleStatusResource resource) {
        var result = vehicleCommandService.handle(new ChangeVehicleStatusCommand(id, resource.status()));
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                VehicleResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('FLEET_MANAGER')")
    @Operation(summary = "Delete a vehicle", description = "Only fleet managers can delete vehicles.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vehicle deleted",
                    content = @Content(schema = @Schema(implementation = MessageResource.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Requires FLEET_MANAGER role"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found")
    })
    public ResponseEntity<?> deleteVehicle(
            @Parameter(description = "Vehicle id", example = "1") @PathVariable Long id) {
        var result = vehicleCommandService.handle(new DeleteVehicleCommand(id));
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                deletedId -> new MessageResource("Vehicle with id " + deletedId + " deleted successfully"),
                HttpStatus.OK);
    }
}
