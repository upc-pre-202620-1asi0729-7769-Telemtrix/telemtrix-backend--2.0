package com.acme.motus.shared.interfaces.rest;

import com.acme.motus.shared.application.result.ApplicationError;
import com.acme.motus.shared.interfaces.rest.transform.ProblemDetailFromApplicationErrorAssembler;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Translates exceptions into RFC 9457 problem details.
 * Standard Spring MVC exceptions are handled by {@link ResponseEntityExceptionHandler};
 * the rest are mapped here with localized messages.
 */
@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private final MessageSource messages;

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(fieldError ->
                errors.putIfAbsent(fieldError.getField(), Objects.toString(fieldError.getDefaultMessage(), "invalid")));
        ex.getBindingResult().getGlobalErrors().forEach(globalError ->
                errors.putIfAbsent(globalError.getObjectName(), Objects.toString(globalError.getDefaultMessage(), "invalid")));

        ApplicationError error = ApplicationError.validationError(
                "error.validation.failed",
                localized("error.validation.failed", "Request validation failed"),
                errors);
        ProblemDetail problem = ProblemDetailFromApplicationErrorAssembler.toProblemDetail(error);
        return handleExceptionInternal(ex, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        ApplicationError error = ApplicationError.validationError(
                "error.request.malformed",
                localized("error.request.malformed", "Malformed or unreadable request body"));
        ProblemDetail problem = ProblemDetailFromApplicationErrorAssembler.toProblemDetail(error);
        return handleExceptionInternal(ex, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetail> handleConstraintViolation(ConstraintViolationException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getConstraintViolations().forEach(violation ->
                errors.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage()));
        return toResponse(ApplicationError.validationError(
                "error.validation.failed",
                localized("error.validation.failed", "Request validation failed"),
                errors));
    }

    /**
     * Value objects and aggregates throw IllegalArgumentException when an invariant is broken.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetail> handleIllegalArgument(IllegalArgumentException ex) {
        return toResponse(ApplicationError.validationError("error.validation.invalid_argument", ex.getMessage()));
    }

    /**
     * Aggregates throw IllegalStateException when a state transition is not allowed.
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ProblemDetail> handleIllegalState(IllegalStateException ex) {
        return toResponse(ApplicationError.businessRuleViolation("error.business_rule.violation", ex.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
        return toResponse(ApplicationError.conflict(
                "error.data.integrity",
                localized("error.data.integrity", "The operation violates a data integrity constraint")));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleAccessDenied(AccessDeniedException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN,
                localized("error.access.denied", "You do not have permission to perform this action"));
        problem.setTitle("Forbidden");
        problem.setProperty("code", "error.access.denied");
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> handleAuthentication(AuthenticationException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                localized("error.authentication.required", "Authentication is required to access this resource"));
        problem.setTitle("Unauthorized");
        problem.setProperty("code", "error.authentication.required");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(Exception ex) {
        log.error("Unexpected error", ex);
        return toResponse(ApplicationError.unexpected(
                "error.unexpected",
                localized("error.unexpected", "An unexpected error occurred. Please try again later")));
    }

    private ResponseEntity<ProblemDetail> toResponse(ApplicationError error) {
        ProblemDetail problem = ProblemDetailFromApplicationErrorAssembler.toProblemDetail(error);
        return ResponseEntity.status(problem.getStatus())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }

    private String localized(String code, String defaultMessage) {
        return messages.getMessage(code, null, defaultMessage, LocaleContextHolder.getLocale());
    }
}
