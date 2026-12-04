package com.acme.motus.iam.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response of a successful sign-in: the user profile plus the JWT. It never contains the password.
 */
@Schema(description = "Authenticated user with the issued JWT")
public record AuthenticatedUserResource(
        @Schema(description = "User id", example = "2")
        Long id,

        @Schema(description = "Email", example = "jefe@motus.com")
        String email,

        @Schema(description = "Full name", example = "María Torres")
        String name,

        @Schema(description = "Role", example = "FLEET_MANAGER", allowableValues = {"DRIVER", "FLEET_MANAGER"})
        String role,

        @Schema(description = "Driver license number (drivers only)", nullable = true)
        String licenseNumber,

        @Schema(description = "Employee code (fleet managers only)", example = "EMP-001", nullable = true)
        String employeeCode,

        @Schema(description = "JWT to send as 'Authorization: Bearer <token>'")
        String token) {
}
