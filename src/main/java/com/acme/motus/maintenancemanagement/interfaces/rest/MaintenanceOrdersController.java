package com.acme.motus.maintenancemanagement.interfaces.rest;

import com.acme.motus.maintenancemanagement.application.commandservices.MaintenanceOrderCommandService;
import com.acme.motus.maintenancemanagement.application.queryservices.MaintenanceOrderQueryService;
import com.acme.motus.maintenancemanagement.domain.model.aggregates.MaintenanceOrder;
import com.acme.motus.maintenancemanagement.domain.model.commands.UpdateMaintenanceOrderStatusCommand;
import com.acme.motus.maintenancemanagement.domain.model.queries.GetAllMaintenanceOrdersQuery;
import com.acme.motus.maintenancemanagement.domain.model.queries.GetMaintenanceOrderByIdQuery;
import com.acme.motus.maintenancemanagement.domain.model.queries.GetMaintenanceOrdersByStatusQuery;
import com.acme.motus.maintenancemanagement.domain.model.valueobjects.MaintenanceStatus;
import com.acme.motus.maintenancemanagement.interfaces.rest.resources.MaintenanceOrderResource;
import com.acme.motus.maintenancemanagement.interfaces.rest.resources.ScheduleMaintenanceOrderResource;
import com.acme.motus.maintenancemanagement.interfaces.rest.resources.UpdateMaintenanceOrderStatusResource;
import com.acme.motus.maintenancemanagement.interfaces.rest.transform.MaintenanceOrderResourceFromEntityAssembler;
import com.acme.motus.maintenancemanagement.interfaces.rest.transform.ScheduleMaintenanceOrderCommandFromResourceAssembler;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/maintenance-orders", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Maintenance Orders", description = "Preventive and corrective maintenance")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class MaintenanceOrdersController {

    private final MaintenanceOrderCommandService maintenanceOrderCommandService;
    private final MaintenanceOrderQueryService maintenanceOrderQueryService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('FLEET_MANAGER')")
    @Operation(summary = "Schedule a maintenance order", description = "Only fleet managers. The order starts as PENDING.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Order scheduled",
                    content = @Content(schema = @Schema(implementation = MaintenanceOrderResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Requires FLEET_MANAGER role"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found")
    })
    public ResponseEntity<?> scheduleMaintenanceOrder(@Valid @RequestBody ScheduleMaintenanceOrderResource resource) {
        var command = ScheduleMaintenanceOrderCommandFromResourceAssembler.toCommandFromResource(resource);
        var result = maintenanceOrderCommandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                MaintenanceOrderResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "List maintenance orders", description = "Newest scheduled first. Optional filter by status. Available to both roles.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orders found",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = MaintenanceOrderResource.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid status value"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    })
    public ResponseEntity<?> getMaintenanceOrders(
            @Parameter(description = "Filter by status") @RequestParam(required = false) MaintenanceStatus status) {
        List<MaintenanceOrder> orders = (status == null)
                ? maintenanceOrderQueryService.handle(new GetAllMaintenanceOrdersQuery())
                : maintenanceOrderQueryService.handle(new GetMaintenanceOrdersByStatusQuery(status));
        List<MaintenanceOrderResource> resources = orders.stream()
                .map(MaintenanceOrderResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a maintenance order by id", description = "Available to both roles.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order found",
                    content = @Content(schema = @Schema(implementation = MaintenanceOrderResource.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    public ResponseEntity<?> getMaintenanceOrderById(
            @Parameter(description = "Order id", example = "1") @PathVariable Long id) {
        var order = maintenanceOrderQueryService.handle(new GetMaintenanceOrderByIdQuery(id));
        return ResponseEntityAssembler.toResponseEntityFromOptional(
                order,
                MaintenanceOrderResourceFromEntityAssembler::toResourceFromEntity,
                "error.maintenance.not_found",
                "Maintenance order with id " + id + " was not found");
    }

    @PatchMapping(value = "/{id}/status", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('FLEET_MANAGER')")
    @Operation(summary = "Change a maintenance order status",
            description = "Only fleet managers. PENDING -> IN_PROGRESS sends the vehicle to maintenance; IN_PROGRESS -> COMPLETED returns the vehicle to service; IN_PROGRESS -> PENDING aborts the work.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status changed",
                    content = @Content(schema = @Schema(implementation = MaintenanceOrderResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Requires FLEET_MANAGER role"),
            @ApiResponse(responseCode = "404", description = "Order not found"),
            @ApiResponse(responseCode = "422", description = "Status transition not allowed")
    })
    public ResponseEntity<?> updateMaintenanceOrderStatus(
            @Parameter(description = "Order id", example = "1") @PathVariable Long id,
            @Valid @RequestBody UpdateMaintenanceOrderStatusResource resource) {
        var result = maintenanceOrderCommandService.handle(
                new UpdateMaintenanceOrderStatusCommand(id, resource.status()));
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                MaintenanceOrderResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }
}
