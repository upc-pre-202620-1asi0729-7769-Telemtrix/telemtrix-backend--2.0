package com.acme.motus.shared.interfaces.rest.transform;

import com.acme.motus.shared.application.result.ApplicationError;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;

import java.net.URI;
import java.time.Instant;

/**
 * Converts an {@link ApplicationError} into an RFC 9457 {@link ProblemDetail}.
 */
public final class ProblemDetailFromApplicationErrorAssembler {

    private static final String PROBLEM_TYPE_PREFIX = "urn:motus:problem:";

    private ProblemDetailFromApplicationErrorAssembler() {
    }

    public static ProblemDetail toProblemDetail(ApplicationError error) {
        HttpStatusCode status = toHttpStatus(error);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, error.message());
        problem.setTitle(titleOf(error.type()));
        problem.setType(URI.create(PROBLEM_TYPE_PREFIX + slugOf(error.type())));
        problem.setProperty("code", error.code());
        problem.setProperty("timestamp", Instant.now().toString());
        if (!error.details().isEmpty()) {
            problem.setProperty("errors", error.details());
        }
        return problem;
    }

    public static HttpStatusCode toHttpStatus(ApplicationError error) {
        return switch (error.type()) {
            case VALIDATION -> HttpStatus.BAD_REQUEST;
            case UNAUTHORIZED -> HttpStatus.UNAUTHORIZED;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case BUSINESS_RULE_VIOLATION -> HttpStatusCode.valueOf(422);
            case CONFLICT -> HttpStatus.CONFLICT;
            case UNEXPECTED -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }

    private static String titleOf(ApplicationError.Type type) {
        return switch (type) {
            case VALIDATION -> "Validation Error";
            case UNAUTHORIZED -> "Unauthorized";
            case NOT_FOUND -> "Resource Not Found";
            case BUSINESS_RULE_VIOLATION -> "Business Rule Violation";
            case CONFLICT -> "Conflict";
            case UNEXPECTED -> "Unexpected Error";
        };
    }

    private static String slugOf(ApplicationError.Type type) {
        return switch (type) {
            case VALIDATION -> "validation-error";
            case UNAUTHORIZED -> "unauthorized";
            case NOT_FOUND -> "not-found";
            case BUSINESS_RULE_VIOLATION -> "business-rule-violation";
            case CONFLICT -> "conflict";
            case UNEXPECTED -> "unexpected-error";
        };
    }
}
