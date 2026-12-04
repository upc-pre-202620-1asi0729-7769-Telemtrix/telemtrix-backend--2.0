package com.acme.motus.inspectionmanagement.interfaces.rest;

import com.acme.motus.iam.application.acl.IamContextFacade;
import com.acme.motus.inspectionmanagement.application.commandservices.InspectionCommandService;
import com.acme.motus.inspectionmanagement.application.queryservices.InspectionQueryService;
import com.acme.motus.inspectionmanagement.domain.model.aggregates.Inspection;
import com.acme.motus.inspectionmanagement.domain.model.queries.GetAllInspectionsQuery;
import com.acme.motus.inspectionmanagement.domain.model.queries.GetInspectionByIdQuery;
import com.acme.motus.inspectionmanagement.domain.model.queries.GetInspectionsByVehicleIdQuery;
import com.acme.motus.inspectionmanagement.interfaces.rest.resources.CreateInspectionResource;
import com.acme.motus.inspectionmanagement.interfaces.rest.resources.InspectionResource;
import com.acme.motus.inspectionmanagement.interfaces.rest.transform.CreateInspectionCommandFromResourceAssembler;
import com.acme.motus.inspectionmanagement.interfaces.rest.transform.InspectionResourceFromEntityAssembler;
import com.acme.motus.shared.application.result.ApplicationError;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/inspections", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Inspections", description = "Vehicle inspections")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class InspectionsController {

    private static final String MANAGER_AUTHORITY = "ROLE_FLEET_MANAGER";

    private final InspectionCommandService inspectionCommandService;
    private final InspectionQueryService inspectionQueryService;
    private final IamContextFacade iamContextFacade;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('DRIVER', 'FLEET_MANAGER')")
    @Operation(summary = "Register an inspection",
            description = "Drivers inspect as themselves (the inspector id comes from the JWT). Fleet managers may register on behalf of another user.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Inspection registered",
                    content = @Content(schema = @Schema(implementation = InspectionResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Requires DRIVER or FLEET_MANAGER role"),
            @ApiResponse(responseCode = "404", description = "Vehicle or inspector not found"),
            @ApiResponse(responseCode = "422", description = "Duplicated item names")
    })
    public ResponseEntity<?> createInspection(@Valid @RequestBody CreateInspectionResource resource,
                                              Authentication authentication) {
        Long callerId = iamContextFacade.fetchUserIdByEmail(authentication.getName());
        Long inspectorId = (isManager(authentication) && resource.inspectorId() != null) ? resource.inspectorId() : callerId;
        if (inspectorId == null || inspectorId <= 0) {
            return ResponseEntityAssembler.toResponseEntityFromError(ApplicationError.unauthorized(
                    "error.authentication.required", "Authentication is required to access this resource"));
        }
        var command = CreateInspectionCommandFromResourceAssembler.toCommandFromResource(resource, inspectorId);
        var result = inspectionCommandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                InspectionResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "List inspections", description = "Newest first. Optional filter by vehicle. Available to both roles.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Inspections found",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = InspectionResource.class)))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    })
    public ResponseEntity<?> getInspections(
            @Parameter(description = "Filter by vehicle id", example = "1") @RequestParam(required = false) Long vehicleId) {
        List<Inspection> inspections = (vehicleId == null)
                ? inspectionQueryService.handle(new GetAllInspectionsQuery())
                : inspectionQueryService.handle(new GetInspectionsByVehicleIdQuery(vehicleId));
        List<InspectionResource> resources = inspections.stream()
                .map(InspectionResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an inspection by id", description = "Available to both roles.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Inspection found",
                    content = @Content(schema = @Schema(implementation = InspectionResource.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "404", description = "Inspection not found")
    })
    public ResponseEntity<?> getInspectionById(
            @Parameter(description = "Inspection id", example = "1") @PathVariable Long id) {
        var inspection = inspectionQueryService.handle(new GetInspectionByIdQuery(id));
        return ResponseEntityAssembler.toResponseEntityFromOptional(
                inspection,
                InspectionResourceFromEntityAssembler::toResourceFromEntity,
                "error.inspection.not_found",
                "Inspection with id " + id + " was not found");
    }

    private static boolean isManager(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> MANAGER_AUTHORITY.equals(authority.getAuthority()));
    }
}
