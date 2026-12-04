package com.acme.motus.iam.domain.model.commands;

import com.acme.motus.iam.domain.model.valueobjects.Role;
import org.jspecify.annotations.Nullable;

/**
 * Registers a new user. The password is raw here and is hashed by the command service.
 */
public record SignUpCommand(
        String email,
        String password,
        String name,
        Role role,
        @Nullable String licenseNumber,
        @Nullable String employeeCode) {

    public SignUpCommand {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must have at least 6 characters");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (role == null) {
            throw new IllegalArgumentException("Role is required");
        }
    }
}
