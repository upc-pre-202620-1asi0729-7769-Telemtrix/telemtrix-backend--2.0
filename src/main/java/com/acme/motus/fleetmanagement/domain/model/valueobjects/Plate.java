package com.acme.motus.fleetmanagement.domain.model.valueobjects;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Vehicle license plate. Accepts formats such as ABC-123, XYZ-789 or GHI-01222.
 * The value is trimmed and upper-cased.
 */
public record Plate(String value) {

    private static final Pattern PATTERN = Pattern.compile("^[A-Z0-9]{2,4}-[A-Z0-9]{3,6}$");

    public Plate {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Plate is required");
        }
        value = value.trim().toUpperCase(Locale.ROOT);
        if (!PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Plate format is invalid: " + value);
        }
    }
}
