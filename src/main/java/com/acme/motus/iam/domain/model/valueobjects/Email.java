package com.acme.motus.iam.domain.model.valueobjects;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Email address value object. The value is trimmed and lower-cased.
 */
public record Email(String address) {

    private static final Pattern PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public Email {
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        address = address.trim().toLowerCase(Locale.ROOT);
        if (address.length() > 150) {
            throw new IllegalArgumentException("Email must not exceed 150 characters");
        }
        if (!PATTERN.matcher(address).matches()) {
            throw new IllegalArgumentException("Email format is invalid: " + address);
        }
    }
}
