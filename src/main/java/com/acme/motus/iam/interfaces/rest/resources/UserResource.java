package com.acme.motus.iam.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Public representation of a user. It never contains the password or its hash.
 */
@Schema(description = "A registered user")
public record UserResource(
        @Schema(description = "User id", example = "1")
        Long id,

        @Schema(description = "Email", example = "conductor@motus.com")
        String email,

        @Schema(description = "Full name", example = "Kevin López")
        String name,

        @Schema(description = "Role", example = "DRIVER", allowableValues = {"DRIVER", "FLEET_MANAGER"})
        String role,

        @Schema(description = "Driver license number (drivers only)", example = "Q12345678", nullable = true)
        String licenseNumber,

        @Schema(description = "Employee code (fleet managers only)", example = "EMP-001", nullable = true)
        String employeeCode) {
}
