package com.acme.motus.shared.interfaces.rest.transform;

import com.acme.motus.shared.application.result.ApplicationError;
import com.acme.motus.shared.application.result.Result;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

import java.util.Optional;
import java.util.function.Function;

/**
 * Converts command/query outcomes into {@link ResponseEntity} instances.
 * Failures are always rendered as RFC 9457 problem details.
 */
public final class ResponseEntityAssembler {

    private ResponseEntityAssembler() {
    }

    /**
     * Success: maps the value to a resource and answers with {@code successStatus}.
     * Failure: answers with a ProblemDetail.
     */
    public static <T, R> ResponseEntity<?> toResponseEntityFromResult(
            Result<T, ApplicationError> result,
            Function<? super T, ? extends R> mapper,
            HttpStatus successStatus) {
        return switch (result) {
            case Result.Success<T, ApplicationError> success ->
                    ResponseEntity.status(successStatus).body(mapper.apply(success.value()));
            case Result.Failure<T, ApplicationError> failure ->
                    toResponseEntityFromError(failure.error());
        };
    }

    /**
     * Success: maps the value to a resource and answers 200 OK.
     */
    public static <T, R> ResponseEntity<?> toResponseEntityFromResult(
            Result<T, ApplicationError> result,
            Function<? super T, ? extends R> mapper) {
        return toResponseEntityFromResult(result, mapper, HttpStatus.OK);
    }

    /**
     * Success: answers with {@code successStatus} and the given fixed body (may be null).
     */
    public static <T> ResponseEntity<?> toResponseEntityFromResult(
            Result<T, ApplicationError> result,
            HttpStatus successStatus,
            Object body) {
        return switch (result) {
            case Result.Success<T, ApplicationError> ignored ->
                    ResponseEntity.status(successStatus).body(body);
            case Result.Failure<T, ApplicationError> failure ->
                    toResponseEntityFromError(failure.error());
        };
    }

    /**
     * Query side: 200 with the mapped resource, or 404 when the Optional is empty.
     */
    public static <T, R> ResponseEntity<?> toResponseEntityFromOptional(
            Optional<T> optional,
            Function<? super T, ? extends R> mapper,
            String notFoundCode,
            String notFoundMessage) {
        return optional
                .<ResponseEntity<?>>map(value -> ResponseEntity.ok(mapper.apply(value)))
                .orElseGet(() -> toResponseEntityFromError(ApplicationError.notFound(notFoundCode, notFoundMessage)));
    }

    public static ResponseEntity<ProblemDetail> toResponseEntityFromError(ApplicationError error) {
        ProblemDetail problem = ProblemDetailFromApplicationErrorAssembler.toProblemDetail(error);
        return ResponseEntity.status(problem.getStatus())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }
}
