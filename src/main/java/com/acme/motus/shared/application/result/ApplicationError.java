package com.acme.motus.shared.application.result;

import java.util.Map;
import java.util.Objects;

/**
 * Application-level error returned inside a failed {@link Result}.
 * <p>
 * {@code code} is a stable, translatable key (for example {@code error.vehicle.not_found}),
 * {@code message} is a human readable default message and {@code details}
 * carries optional extra information (for example field errors).
 */
public record ApplicationError(Type type, String code, String message, Map<String, String> details) {

    public enum Type {
        VALIDATION,
        UNAUTHORIZED,
        NOT_FOUND,
        BUSINESS_RULE_VIOLATION,
        CONFLICT,
        UNEXPECTED
    }

    public ApplicationError {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(code, "code must not be null");
        message = (message == null || message.isBlank()) ? code : message;
        details = (details == null) ? Map.of() : Map.copyOf(details);
    }

    public static ApplicationError validationError(String code, String message) {
        return new ApplicationError(Type.VALIDATION, code, message, Map.of());
    }

    public static ApplicationError validationError(String code, String message, Map<String, String> details) {
        return new ApplicationError(Type.VALIDATION, code, message, details);
    }

    public static ApplicationError unauthorized(String code, String message) {
        return new ApplicationError(Type.UNAUTHORIZED, code, message, Map.of());
    }

    public static ApplicationError notFound(String code, String message) {
        return new ApplicationError(Type.NOT_FOUND, code, message, Map.of());
    }

    public static ApplicationError businessRuleViolation(String code, String message) {
        return new ApplicationError(Type.BUSINESS_RULE_VIOLATION, code, message, Map.of());
    }

    public static ApplicationError conflict(String code, String message) {
        return new ApplicationError(Type.CONFLICT, code, message, Map.of());
    }

    public static ApplicationError unexpected(String code, String message) {
        return new ApplicationError(Type.UNEXPECTED, code, message, Map.of());
    }

    public static ApplicationError unexpected(Throwable throwable) {
        String message = throwable.getMessage() == null ? throwable.getClass().getSimpleName() : throwable.getMessage();
        return new ApplicationError(Type.UNEXPECTED, "error.unexpected", message, Map.of());
    }
}
