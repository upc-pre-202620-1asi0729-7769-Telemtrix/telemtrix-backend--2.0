package com.acme.motus.iam.domain.model.valueobjects;

/**
 * Already-hashed password (BCrypt). The domain never stores raw passwords.
 */
public record PasswordHash(String value) {

    public PasswordHash {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Password hash is required");
        }
    }

    @Override
    public String toString() {
        return "PasswordHash[value=****]";
    }
}
