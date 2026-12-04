package com.acme.motus.iam.interfaces.rest;

import com.acme.motus.iam.application.commandservices.UserCommandService;
import com.acme.motus.iam.application.queryservices.UserQueryService;
import com.acme.motus.iam.domain.model.queries.GetAllUsersQuery;
import com.acme.motus.iam.domain.model.queries.GetUserByEmailQuery;
import com.acme.motus.iam.domain.model.queries.GetUserByIdQuery;
import com.acme.motus.iam.interfaces.rest.resources.SignUpResource;
import com.acme.motus.iam.interfaces.rest.resources.UserResource;
import com.acme.motus.iam.interfaces.rest.transform.SignUpCommandFromResourceAssembler;
import com.acme.motus.iam.interfaces.rest.transform.UserResourceFromEntityAssembler;
import com.acme.motus.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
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

@RestController
@RequestMapping(value = "/api/v1/users", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Users", description = "User registration and lookup")
@RequiredArgsConstructor
public class UsersController {

    private final UserCommandService userCommandService;
    private final UserQueryService userQueryService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @SecurityRequirements
    @Operation(summary = "Register a user", description = "Public endpoint. A DRIVER needs a license number; a FLEET_MANAGER needs an employee code.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User created",
                    content = @Content(schema = @Schema(implementation = UserResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "409", description = "Email already registered")
    })
    public ResponseEntity<?> signUp(@Valid @RequestBody SignUpResource resource) {
        var command = SignUpCommandFromResourceAssembler.toCommandFromResource(resource);
        var result = userCommandService.handle(command);
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                UserResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasRole('FLEET_MANAGER')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "List all users", description = "Only fleet managers can list users.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Users found",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = UserResource.class)))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Requires FLEET_MANAGER role")
    })
    public ResponseEntity<?> getAllUsers() {
        var users = userQueryService.handle(new GetAllUsersQuery());
        var resources = users.stream()
                .map(UserResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/by-email")
    @PreAuthorize("hasRole('FLEET_MANAGER') or #email.toLowerCase() == authentication.name")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get a user by email", description = "Fleet managers can query anyone; other users can only query themselves.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found",
                    content = @Content(schema = @Schema(implementation = UserResource.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Not allowed to query this user"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<?> getUserByEmail(
            @Parameter(description = "User email", example = "conductor@motus.com") @RequestParam String email) {
        var user = userQueryService.handle(new GetUserByEmailQuery(email));
        return ResponseEntityAssembler.toResponseEntityFromOptional(
                user,
                UserResourceFromEntityAssembler::toResourceFromEntity,
                "error.user.not_found",
                "User with email " + email + " was not found");
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('FLEET_MANAGER') or #id == authentication.principal.userId")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get a user by id", description = "Fleet managers can query anyone; other users can only query themselves.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found",
                    content = @Content(schema = @Schema(implementation = UserResource.class))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Not allowed to query this user"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<?> getUserById(
            @Parameter(description = "User id", example = "1") @PathVariable Long id) {
        var user = userQueryService.handle(new GetUserByIdQuery(id));
        return ResponseEntityAssembler.toResponseEntityFromOptional(
                user,
                UserResourceFromEntityAssembler::toResourceFromEntity,
                "error.user.not_found",
                "User with id " + id + " was not found");
    }
}
