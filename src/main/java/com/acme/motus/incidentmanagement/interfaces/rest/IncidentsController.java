package com.acme.motus.incidentmanagement.interfaces.rest;

import com.acme.motus.iam.application.acl.IamContextFacade;
import com.acme.motus.incidentmanagement.application.commandservices.IncidentCommandService;
import com.acme.motus.incidentmanagement.application.queryservices.IncidentQueryService;
import com.acme.motus.incidentmanagement.domain.model.aggregates.Incident;
import com.acme.motus.incidentmanagement.domain.model.commands.AssignMaintenanceOrderToIncidentCommand;
import com.acme.motus.incidentmanagement.domain.model.commands.DeleteIncidentCommand;
import com.acme.motus.incidentmanagement.domain.model.commands.ResolveIncidentCommand;
import com.acme.motus.incidentmanagement.domain.model.queries.GetAllIncidentsQuery;
import com.acme.motus.incidentmanagement.domain.model.queries.GetIncidentByIdQuery;
import com.acme.motus.incidentmanagement.domain.model.queries.GetIncidentsBySeverityQuery;
import com.acme.motus.incidentmanagement.domain.model.queries.GetIncidentsByVehicleIdQuery;
import com.acme.motus.incidentmanagement.domain.model.valueobjects.IncidentStatus;
import com.acme.motus.incidentmanagement.domain.model.valueobjects.Severity;
import com.acme.motus.incidentmanagement.interfaces.rest.resources.AssignMaintenanceOrderResource;
import com.acme.motus.incidentmanagement.interfaces.rest.resources.CreateIncidentResource;
import com.acme.motus.incidentmanagement.interfaces.rest.resources.IncidentResource;
import com.acme.motus.incidentmanagement.interfaces.rest.transform.IncidentResourceFromEntityAssembler;
import com.acme.motus.incidentmanagement.interfaces.rest.transform.ReportIncidentCommandFromResourceAssembler;
import com.acme.motus.shared.application.result.ApplicationError;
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
import org.springframework.security.core.Authentication;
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
@RequestMapping(value = "/api/v1/incidents", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Incidents", description = "Incident reporting")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class IncidentsController {

    private static final String MANAGER_AUTHORITY = "ROLE_FLEET_MANAGER";

    private final IncidentCommandService incidentCommandService;
    private final IncidentQueryService incidentQueryService;
    private final IamContextFacade iamContextFacade;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('DRIVER', 'FLEET_MANAGER')")
    @Operation(summary = "Report an incident",
            description = "Drivers report incidents as themselves (the driver id comes from the JWT). Fleet managers may report on behalf of a driver.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Incident reported",
                    content = @Content(schema = @Schema(implementation = IncidentResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Requires DRIVER or FLEET_MANAGER role"),
            @ApiResponse(responseCode = "404", description = "Vehicle or driver not found")
    })
    public ResponseEntity<?> reportIncident(@Valid @RequestBody CreateIncidentResource resource,
                                            Authentication authentication) {
        Long callerId = iamContextFacade.fetchUserIdByEmail(authentication.getName());
        Long driverId = (isManager(authentication) && resource.driverId() != null) ? resource.driverId() : callerId;
        if (driverId == null || driverId <= 0) {
            return ResponseEntityAssembler.toResponseEntityFromError(ApplicationError.unauthorized(
                    "error.authentication.required", "Authentication is required to access this resource"));
        }
        var command = ReportIncidentCommandFromResourceAssembler.toCommandFromResource(resource, driverId);
        var result = incidentCommandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                IncidentResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "List incidents",
            description = "Newest first. Optional filters by vehicle, severity and/or status. Available to both roles.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Incidents found",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = IncidentResource.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid filter value"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    })
    public ResponseEntity<?> getIncidents(
            @Parameter(description = "Filter by vehicle id", example = "2") @RequestParam(required = false) Long vehicleId,
            @Parameter(description = "Filter by severity") @RequestParam(required = false) Severity severity,
            @Parameter(description = "Filter by status") @RequestParam(required = false) IncidentStatus status) {
        List<Incident> incidents;
        if (vehicleId != null) {
            incidents = incidentQueryService.handle(new GetIncidentsByVehicleIdQuery(vehicleId));
            if (severity != null) {
                incidents = incidents.stream().filter(incident -> incident.getSeverity() == severity).toList();
            }
        } else if (severity != null) {
            incidents = incidentQueryService.handle(new GetIncidentsBySeverityQuery(severity));
        } else {
            incidents = incidentQueryService.handle(new GetAllIncidentsQuery());
        }
        if (status != null) {
            incidents = incidents.stream().filter(incident -> incident.getStatus() == status).toList();
        }
        List<IncidentResource> resources = incidents.stream()
                .map(IncidentResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an incident by id", description = "Available to both roles.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Incident found",
                    content = @Content(schema = @Schema(implementation = IncidentResource.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "404", description = "Incident not found")
    })
    public ResponseEntity<?> getIncidentById(
            @Parameter(description = "Incident id", example = "1") @PathVariable Long id) {
        var incident = incidentQueryService.handle(new GetIncidentByIdQuery(id));
        return ResponseEntityAssembler.toResponseEntityFromOptional(
                incident,
                IncidentResourceFromEntityAssembler::toResourceFromEntity,
                "error.incident.not_found",
                "Incident with id " + id + " was not found");
    }

    @PutMapping(value = "/{id}/maintenance-order", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('FLEET_MANAGER')")
    @Operation(summary = "Give maintenance to an incident",
            description = "Only a fleet manager decides how an incident is handled: links the maintenance order and moves the incident to IN_MAINTENANCE.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Incident updated",
                    content = @Content(schema = @Schema(implementation = IncidentResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Requires FLEET_MANAGER role"),
            @ApiResponse(responseCode = "404", description = "Incident not found"),
            @ApiResponse(responseCode = "409", description = "Incident already resolved")
    })
    public ResponseEntity<?> assignMaintenanceOrder(
            @Parameter(description = "Incident id", example = "1") @PathVariable Long id,
            @Valid @RequestBody AssignMaintenanceOrderResource resource) {
        var result = incidentCommandService.handle(
                new AssignMaintenanceOrderToIncidentCommand(id, resource.maintenanceOrderId()));
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result, IncidentResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.OK);
    }

    @PatchMapping("/{id}/resolve")
    @PreAuthorize("hasRole('FLEET_MANAGER')")
    @Operation(summary = "Resolve an incident",
            description = "Only a fleet manager can mark an incident as resolved. Nothing resolves incidents automatically.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Incident resolved",
                    content = @Content(schema = @Schema(implementation = IncidentResource.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Requires FLEET_MANAGER role"),
            @ApiResponse(responseCode = "404", description = "Incident not found"),
            @ApiResponse(responseCode = "409", description = "Incident already resolved")
    })
    public ResponseEntity<?> resolveIncident(
            @Parameter(description = "Incident id", example = "1") @PathVariable Long id) {
        var result = incidentCommandService.handle(new ResolveIncidentCommand(id));
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result, IncidentResourceFromEntityAssembler::toResourceFromEntity, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('FLEET_MANAGER')")
    @Operation(summary = "Delete an incident", description = "Only fleet managers can delete incidents.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Incident deleted",
                    content = @Content(schema = @Schema(implementation = MessageResource.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Requires FLEET_MANAGER role"),
            @ApiResponse(responseCode = "404", description = "Incident not found")
    })
    public ResponseEntity<?> deleteIncident(
            @Parameter(description = "Incident id", example = "1") @PathVariable Long id) {
        var result = incidentCommandService.handle(new DeleteIncidentCommand(id));
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                deletedId -> new MessageResource("Incident with id " + deletedId + " deleted successfully"),
                HttpStatus.OK);
    }

    private static boolean isManager(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> MANAGER_AUTHORITY.equals(authority.getAuthority()));
    }
}
