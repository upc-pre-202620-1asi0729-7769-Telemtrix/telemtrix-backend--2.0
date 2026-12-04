package com.acme.motus.iam.interfaces.rest.resources;

import com.acme.motus.iam.domain.model.valueobjects.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Data required to register a new user")
public record SignUpResource(
        @Schema(description = "Unique email address", example = "nuevo.conductor@motus.com")
        @NotBlank(message = "{validation.required}")
        @Email(message = "{validation.email.invalid}")
        @Size(max = 150, message = "{validation.size}")
        String email,

        @Schema(description = "Raw password (minimum 6 characters)", example = "123456", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank(message = "{validation.required}")
        @Size(min = 6, max = 100, message = "{validation.size}")
        String password,

        @Schema(description = "Full name", example = "Kevin López")
        @NotBlank(message = "{validation.required}")
        @Size(max = 120, message = "{validation.size}")
        String name,

        @Schema(description = "Role of the user", example = "DRIVER")
        @NotNull(message = "{validation.required}")
        Role role,

        @Schema(description = "Driver license number (required when role is DRIVER)", example = "Q12345678", nullable = true)
        @Size(max = 30, message = "{validation.size}")
        String licenseNumber,

        @Schema(description = "Employee code (required when role is FLEET_MANAGER)", example = "EMP-001", nullable = true)
        @Size(max = 30, message = "{validation.size}")
        String employeeCode) {
}
