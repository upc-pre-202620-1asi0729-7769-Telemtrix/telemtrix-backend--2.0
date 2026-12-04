package com.acme.motus.iam.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credentials used to obtain a JWT")
public record SignInResource(
        @Schema(description = "User email", example = "jefe@motus.com")
        @NotBlank(message = "{validation.required}")
        String email,

        @Schema(description = "Raw password", example = "123456", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank(message = "{validation.required}")
        String password) {
}
